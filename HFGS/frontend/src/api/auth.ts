import request from './request'

export interface LoginReq {
  username: string
  password: string
}

export interface RegisterReq {
  username: string
  password?: string
  email?: string
  phone?: string
  verifyCode?: string
}

export interface AuthRes {
  token: string
  username: string
  role: string
}

export const login = (data: LoginReq) => request.post<any, { data: AuthRes }>('/auth/login', data)
export const register = (data: RegisterReq) => request.post<any, { data: AuthRes }>('/auth/register', data)
export const forgotPassword = (data: { account: string; verifyCode: string; newPassword: string }) =>
  request.post('/auth/forgot-password', data)
