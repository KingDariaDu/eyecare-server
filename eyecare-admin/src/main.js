import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './styles/main.css'

// 请求层已经用 ElMessage 提示过的错误，不再作为未捕获异常抛出
window.addEventListener('unhandledrejection', (event) => {
  if (event.reason && event.reason.__handled) {
    event.preventDefault()
  }
})

const app = createApp(App)
for (const [key, comp] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, comp)
}
app.use(ElementPlus, { locale: zhCn })
app.use(router)
app.mount('#app')
