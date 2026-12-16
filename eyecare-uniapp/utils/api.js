/**
 * utils/api.js - 接口层（与后端 /api/v1 一一对应）
 */
const app = () => getApp();

module.exports = {
  // ---------- 认证 ----------
  login: (username, password) => app().request({ url: '/auth/login', method: 'POST', data: { username, password }, loading: true }),
  register: (data) => app().request({ url: '/auth/register', method: 'POST', data, loading: true }),
  me: () => app().request({ url: '/auth/me', silent: true }),
  updateProfile: (data) => app().request({ url: '/auth/me', method: 'PUT', data, loading: true }),
  changePassword: (oldPassword, newPassword) => app().request({ url: '/auth/password', method: 'PUT', data: { oldPassword, newPassword }, loading: true }),
  logout: () => app().request({ url: '/auth/logout', method: 'POST', silent: true }),
  resetPassword: (data) => app().request({ url: '/auth/reset-password', method: 'POST', data, loading: true }),

  // ---------- 检查项目 ----------
  listExams: () => app().request({ url: '/exams', silent: true }),

  // ---------- 预约 ----------
  createAppointment: (data) => app().request({ url: '/appointments', method: 'POST', data, loading: true }),
  myAppointments: (pageNum, pageSize) => app().request({ url: '/appointments/my', data: { pageNum, pageSize }, silent: true }),
  cancelAppointment: (id) => app().request({ url: '/appointments/' + id + '/cancel', method: 'POST', loading: true }),

  // ---------- 检测结果 ----------
  createResult: (data) => app().request({ url: '/results', method: 'POST', data, loading: true }),
  myResults: (pageNum, pageSize) => app().request({ url: '/results/my', data: { pageNum, pageSize }, silent: true }),
  myTrend: (examId) => app().request({ url: '/results/trend', data: { examId }, silent: true }),

  // ---------- 问卷 ----------
  submitSurvey: (data) => app().request({ url: '/surveys', method: 'POST', data, loading: true }),
  mySurveys: () => app().request({ url: '/surveys/my', silent: true }),

  // ---------- 留言 ----------
  createMessage: (content) => app().request({ url: '/messages', method: 'POST', data: { content }, loading: true }),
  myMessages: (pageNum, pageSize) => app().request({ url: '/messages/my', data: { pageNum, pageSize }, silent: true }),

  // ---------- 统计 ----------
  myStats: () => app().request({ url: '/stats/mine', silent: true })
};
