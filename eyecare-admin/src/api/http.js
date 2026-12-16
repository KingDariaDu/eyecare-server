import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '@/stores/auth'

// 统一请求实例：注入 JWT、按业务码分流、401 自动回到登录页
const http = axios.create({
  baseURL: '/api/v1',
  timeout: 15000
})

let redirecting = false

// 标记业务错误的"已提示"状态，避免各页面重复 try/catch 造成未捕获 Promise
function handled(message) {
  const error = new Error(message)
  error.__handled = true
  return error
}

function toLogin(message) {
  if (redirecting) return
  redirecting = true
  clearAuth()
  ElMessage.error(message || '登录状态已失效，请重新登录')
  const current = window.location.hash || '#/'
  const redirect = current.startsWith('#/login') ? '' : '?redirect=' + encodeURIComponent(current.replace('#', ''))
  window.location.hash = '#/login' + redirect
  setTimeout(() => { redirecting = false }, 800)
}

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers['X-Token'] = token
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body.code === 'number') {
      if (body.code === 0) return body.data
      if (body.code === 401) {
        toLogin(body.msg)
        return Promise.reject(handled(body.msg || '未登录'))
      }
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(handled(body.msg || '请求失败'))
    }
    return body
  },
  (error) => {
    const status = error.response?.status
    const msg = error.response?.data?.msg || error.message || '网络异常'
    if (status === 401) {
      toLogin(msg)
    } else {
      ElMessage.error(msg)
    }
    error.__handled = true
    return Promise.reject(error)
  }
)

export default http
