
import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
})

// Attach saved authentication credentials
api.interceptors.request.use((config) => {
  const auth = sessionStorage.getItem('auth')

  if (auth) {
    config.headers.Authorization = `Basic ${auth}`
  }

  return config
})

export default api
