import request from './request'

export interface DailyMood {
  id: number
  userId: number
  recordDate: string
  mood: string
}

export const getDailyMood = (date?: string) =>
  request.get<any, { data: DailyMood | null }>('/daily-mood', { params: { date } })

export const saveDailyMood = (data: { date?: string; mood: string }) =>
  request.put<any, { data: DailyMood }>('/daily-mood', data)
