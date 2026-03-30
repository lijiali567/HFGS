import request from './request'

export interface WeightRecord {
  id: number
  userId: number
  date: string
  weight: number
}

export const addWeight = (date: string, weight: number) => request.post<any, { data: WeightRecord }>('/weight', null, { params: { date, weight } })
export const getWeightList = () => request.get<any, { data: WeightRecord[] }>('/weight/list')
export const getWeightTrend = (start: string, end: string) => request.get<any, { data: WeightRecord[] }>('/weight/trend', { params: { start, end } })
export const deleteWeight = (id: number) => request.delete(`/weight/${id}`)
