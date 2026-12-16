import { createRouter, createWebHashHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '@/stores/auth'
import AdminLayout from '@/layout/AdminLayout.vue'

// history 模式需要服务端回退，这里用 hash 模式，静态资源托管即可直接刷新
const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: AdminLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/DashboardView.vue'), meta: { title: '数据概览' } },
      { path: 'appointments', name: 'appointments', component: () => import('@/views/AppointmentsView.vue'), meta: { title: '预约管理' } },
      { path: 'results', name: 'results', component: () => import('@/views/ResultsView.vue'), meta: { title: '检测结果' } },
      { path: 'users', name: 'users', component: () => import('@/views/UsersView.vue'), meta: { title: '用户管理' } },
      { path: 'messages', name: 'messages', component: () => import('@/views/MessagesView.vue'), meta: { title: '留言反馈' } },
      { path: 'surveys', name: 'surveys', component: () => import('@/views/SurveysView.vue'), meta: { title: '问卷记录' } },
      { path: 'exams', name: 'exams', component: () => import('@/views/ExamsView.vue'), meta: { title: '检查项目' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.meta.public) return true
  if (!auth.token) return { path: '/login', query: { redirect: to.fullPath } }
  if (auth.user && auth.user.role !== 'ADMIN') {
    ElMessage.warning('当前账号不是管理员，无法进入后台')
    return { path: '/login' }
  }
  return true
})

router.afterEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '视力健康管理平台'
})

export default router
