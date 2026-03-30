import request from './request'

export interface DietPlanItem {
  id?: number
  foodId?: number
  food?: { id: number; name: string; calorie: number; protein: number; fat: number; carbohydrate: number }
  quantity: number
  mealType?: string
}

export interface DietPlan {
  id: number
  userId: number
  date: string
  totalCalorie: number
  planType?: string
  items: DietPlanItem[]
}

export interface DietPlanUpdateReq {
  items: { foodId: number; quantity: number; mealType?: string }[]
}

export const getSuggest = () => request.get<any, { data: { planType: string; recommendedCalorie: number } }>('/diet-plan/suggest')
export const generatePlan = (date?: string, planType?: string) =>
  request.post<any, { data: DietPlan }>('/diet-plan/generate', null, { params: { date, planType } })
export const getPlanList = () => request.get<any, { data: DietPlan[] }>('/diet-plan/list')
export const getPlanByDate = (date: string) => request.get<any, { data: DietPlan }>(`/diet-plan/date/${date}`)
export const updatePlan = (id: number, data: DietPlanUpdateReq) => request.put<any, { data: DietPlan }>(`/diet-plan/${id}`, data)
export const deletePlan = (id: number) => request.delete(`/diet-plan/${id}`)
