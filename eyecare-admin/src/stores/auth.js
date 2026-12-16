import { reactive, computed } from 'vue'

const TOKEN_KEY = 'eyecare_admin_token'
const USER_KEY = 'eyecare_admin_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const auth = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

export const isLoggedIn = computed(() => !!auth.token)
export const isAdmin = computed(() => auth.user?.role === 'ADMIN')

export function getToken() {
  return auth.token
}

export function setAuth(token, user) {
  auth.token = token || ''
  auth.user = user || null
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
  if (user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  } else {
    localStorage.removeItem(USER_KEY)
  }
}

export function clearAuth() {
  setAuth('', null)
}
