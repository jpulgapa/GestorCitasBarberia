import { http } from './http'

export const getBarbers = () => http.get('/barbers')
