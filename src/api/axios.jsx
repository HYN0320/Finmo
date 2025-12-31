import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8083',
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('accessToken') // 여기가 핵심!
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default api
