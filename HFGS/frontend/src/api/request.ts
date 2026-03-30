import axios from 'axios'
import type { InternalAxiosRequestConfig } from 'axios'

export type AppAxiosRequestConfig = InternalAxiosRequestConfig & { skipAuthRedirect?: boolean }

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  res => {
    const body = res.data as { code?: number; message?: string; data?: unknown }
    if (body.code != null && body.code !== 200) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body as { data: unknown }
  },
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      const cfg = err.config as AppAxiosRequestConfig | undefined
      if (!cfg?.skipAuthRedirect) {
        window.location.href = '/login'
      }
    }
    return Promise.reject(err.response?.data?.message || err.message || '网络错误')
  }
)

export default request
