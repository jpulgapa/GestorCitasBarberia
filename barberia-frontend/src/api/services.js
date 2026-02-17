import { http } from './http'

export const getServices = () => http.get('/services')
