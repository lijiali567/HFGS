import request, { type AppAxiosRequestConfig } from './request'

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  avatar?: string
  email?: string
  phone?: string
  height?: number
  weight?: number
  age?: number
  gender?: string
  activityLevel?: string
  role: string
  status?: string
  bmi?: number
  bmr?: number
  dailyCalorieNeed?: number
}

export interface UserUpdateReq {
  height?: number
  weight?: number
  age?: number
  gender?: string
  activityLevel?: string
  nickname?: string
  avatar?: string
  email?: string
  phone?: string
}

export const getUserInfo = () => request.get<any, { data: UserInfo }>('/user/info')

/** 校验当前 token 是否仍有效（不会触发 401 时的整页跳转，交给路由守卫处理） */
export const validateSession = () =>
  request.get<any, { data: UserInfo }>('/user/info', { skipAuthRedirect: true } as AppAxiosRequestConfig)
export const updateUserInfo = (data: UserUpdateReq) => request.put<any, { data: UserInfo }>('/user/info', data)
export const changePassword = (data: { oldPassword: string; newPassword: string }) => request.put('/user/password', data)

export const uploadAvatar = (file: File) => {
  const body = new FormData()
  body.append('file', file)
  return request.post<any, { data: UserInfo }>('/user/avatar', body)
}
