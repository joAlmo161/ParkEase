import { http } from './client'

// Every function returns the data sent by the Java backend. No business logic here.

export const spotsApi = {
  list: (filters = {}) => http.get('/spots', { params: clean(filters) }).then((r) => r.data),
  get: (id) => http.get(`/spots/${id}`).then((r) => r.data),
  create: (body) => http.post('/spots', body).then((r) => r.data),
  update: (id, body) => http.put(`/spots/${id}`, body).then((r) => r.data),
  remove: (id) => http.delete(`/spots/${id}`),
  changeStatus: (id, action) => http.patch(`/spots/${id}/status`, { action }).then((r) => r.data),
}

export const reservationsApi = {
  list: (scope) => http.get('/reservations', { params: clean({ scope }) }).then((r) => r.data),
  quote: (body) => http.post('/reservations/quote', body).then((r) => r.data),
  book: (body) => http.post('/reservations', body).then((r) => r.data),
  cancel: (id) => http.post(`/reservations/${id}/cancel`).then((r) => r.data),
  checkIn: (id) => http.post(`/reservations/${id}/check-in`).then((r) => r.data),
  complete: (id) => http.post(`/reservations/${id}/complete`).then((r) => r.data),
}

export const dashboardApi = {
  stats: () => http.get('/dashboard/stats').then((r) => r.data),
  activity: () => http.get('/dashboard/activity').then((r) => r.data),
}

function clean(params) {
  return Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v != null))
}
