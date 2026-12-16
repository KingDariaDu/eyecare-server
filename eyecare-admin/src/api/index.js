import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  logout: () => http.post('/auth/logout'),
  me: () => http.get('/auth/me'),
  updateMe: (data) => http.put('/auth/me', data),
  changePassword: (data) => http.put('/auth/password', data)
}

export const userApi = {
  page: (params) => http.get('/users', { params }),
  detail: (id) => http.get('/users/' + id),
  remove: (id) => http.delete('/users/' + id)
}

export const examApi = {
  all: () => http.get('/exams'),
  page: (params) => http.get('/exams/page', { params }),
  create: (data) => http.post('/exams', data),
  update: (id, data) => http.put('/exams/' + id, data),
  remove: (id) => http.delete('/exams/' + id)
}

export const appointmentApi = {
  page: (params) => http.get('/appointments', { params }),
  my: (params) => http.get('/appointments/my', { params }),
  confirm: (id) => http.post('/appointments/' + id + '/confirm'),
  complete: (id) => http.post('/appointments/' + id + '/complete'),
  cancel: (id) => http.post('/appointments/' + id + '/cancel')
}

export const resultApi = {
  page: (params) => http.get('/results', { params }),
  remove: (id) => http.delete('/results/' + id),
  trend: (examId) => http.get('/results/trend', { params: { examId } })
}

export const messageApi = {
  page: (params) => http.get('/messages', { params }),
  reply: (id, reply) => http.post('/messages/' + id + '/reply', { reply }),
  remove: (id) => http.delete('/messages/' + id)
}

export const surveyApi = {
  page: (params) => http.get('/surveys', { params })
}

export const statsApi = {
  overview: () => http.get('/stats/overview'),
  mine: () => http.get('/stats/mine')
}
