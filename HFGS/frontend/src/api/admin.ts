import request from './request'
import type { Food } from './food'
import type { Recipe } from './recipe'

export interface AdminUser {
  id: number
  username: string
  email?: string
  phone?: string
  avatar?: string
  status?: string
  height?: number
  weight?: number
  age?: number
  gender?: string
  role: string
}

export const getUsers = () => request.get<any, { data: AdminUser[] }>('/admin/users')
export const setUserStatus = (id: number, status: string) => request.put(`/admin/users/${id}/status`, null, { params: { status } })
export const deleteUser = (id: number) => request.delete(`/admin/users/${id}`)
export const updateUserBasic = (id: number, data: Partial<Pick<AdminUser, 'username' | 'email' | 'phone' | 'status' | 'role'>>) =>
  request.put<any, { data: AdminUser }>(`/admin/users/${id}`, data)
export const addUser = (data: { username: string; password: string; email?: string; phone?: string; role: string; status?: string }) =>
  request.post<any, { data: AdminUser }>('/admin/users', data)
export const getFoods = (name?: string, category?: string) => request.get<any, { data: Food[] }>('/admin/foods', { params: { name, category } })
export const addFood = (data: Partial<Food>) => request.post<any, { data: Food }>('/admin/foods', data)
export const updateFood = (id: number, data: Partial<Food>) => request.put<any, { data: Food }>(`/admin/foods/${id}`, data)
export const deleteFood = (id: number) => request.delete(`/admin/foods/${id}`)
export const getRecipes = (page?: number, size?: number) => request.get<any, { data: { content: Recipe[]; totalElements: number } }>('/admin/recipes', { params: { page, size } })
export const addRecipe = (data: Partial<Recipe>) => request.post<any, { data: Recipe }>('/admin/recipes', data)
export const updateRecipe = (id: number, data: Partial<Recipe>) => request.put<any, { data: Recipe }>(`/admin/recipes/${id}`, data)
export const deleteRecipe = (id: number) => request.delete(`/admin/recipes/${id}`)
