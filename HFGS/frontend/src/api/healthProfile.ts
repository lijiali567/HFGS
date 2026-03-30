import request from './request'

export interface HealthProfile {
  id: number
  userId: number
  healthGoal?: string
  allergyIngredients?: string
  chronicDiseases?: string
  tastePreference?: string
  ingredientPreference?: string
}

export const getHealthProfile = () => request.get<any, { data: HealthProfile }>('/health-profile')
export const saveHealthProfile = (data: Partial<HealthProfile>) => request.put<any, { data: HealthProfile }>('/health-profile', data)
