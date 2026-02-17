import { http } from './http'

// Si tu backend expone GET /api/availability (público o protegido)
export const getAvailability = (params) =>
  http.get('/availability', { params })

// POST /api/appointments (protegido)
export const createAppointment = (data) =>
  http.post('/appointments', data)

export const getMyAppointments = () =>
  http.get('/appointments/my')

export const getPendingAppointments = () =>
  http.get('/appointments/pending')

export const cancelMyAppointment = (id) =>
  http.delete(`/appointments/my/${id}`)

export const cancelAppointmentAdmin = (id) =>
  http.delete(`/appointments/${id}`)
