import axios from 'axios'
import { ElMessage } from 'element-plus'

const apiBase = window.__CAMPUS_CONFIG__?.apiBase || ''

const http = axios.create({
  baseURL: apiBase,
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('campus_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

http.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && typeof payload.code !== 'undefined') {
      if (payload.code !== 0) {
        ElMessage.error(payload.message || '请求失败')
        return Promise.reject(new Error(payload.message || '请求失败'))
      }
      return payload.data
    }
    return payload
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络连接失败'
    ElMessage.error(message)
    if (status === 401) {
      localStorage.removeItem('campus_token')
      localStorage.removeItem('campus_user')
      if (!location.hash.includes('/login')) location.hash = '#/login'
    }
    return Promise.reject(error)
  }
)

export const assetUrl = (url) => {
  if (!url) return ''
  if (/^https?:\/\//.test(url)) return url
  return `${apiBase}${url}`
}

export default http
