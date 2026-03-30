import request from './request'

export interface DietCheckIn {
  id: number
  userId: number
  date: string
  mealType?: string
  foodOrRecipe?: string
  foodId?: number
  quantity?: number
  calorie?: number
  protein?: number
  fat?: number
  carbohydrate?: number
}

export const addCheckIn = (data: { date?: string; mealType?: string; foodId?: number; quantity?: number; name?: string; calorie?: number; protein?: number; fat?: number; carbohydrate?: number }) =>
  request.post<any, { data: DietCheckIn }>('/check-in', data)
export const getCheckInByDate = (date: string) => request.get<any, { data: DietCheckIn[] }>(`/check-in/date/${date}`)
export const getCheckInRange = (start: string, end: string) => request.get<any, { data: DietCheckIn[] }>('/check-in/range', { params: { start, end } })
export const deleteCheckIn = (id: number) => request.delete(`/check-in/${id}`)
