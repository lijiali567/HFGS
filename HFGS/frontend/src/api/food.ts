import request from './request'

export interface Food {
  id: number
  name: string
  calorie: number
  protein: number
  fat: number
  carbohydrate: number
  category?: string
}

export const getFoodList = (name?: string) =>
  request.get<any, { data: Food[] }>('/food/list', { params: { name } })
