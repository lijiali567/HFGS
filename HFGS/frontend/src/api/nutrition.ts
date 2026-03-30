import request from './request'

export interface DailyIntake {
  id: number
  userId: number
  date: string
  totalCalorie: number
  totalProtein: number
  totalFat: number
  totalCarbohydrate: number
}

export const getNutritionTrend = (days = 7) =>
  request.get<any, { data: DailyIntake[] }>('/nutrition/trend', { params: { days } })
export const getNutritionByDate = (date: string) =>
  request.get<any, { data: DailyIntake }>(`/nutrition/date/${date}`)
