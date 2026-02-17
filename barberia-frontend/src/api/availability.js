import { http } from './http'

export const getAvailability = ({ barberId, day, stepMinutes = 5 }) =>
  http.get('/availability', { params: { barberId, day, stepMinutes } })
