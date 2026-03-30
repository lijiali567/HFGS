import request from './request'

export interface BodyMetricRecord {
  id?: number
  userId?: number
  recordDate: string
  systolic?: number
  diastolic?: number
  bloodSugar?: number
  heartRate?: number
  weight?: number
  note?: string
}

export interface ExerciseRecord {
  id?: number
  userId?: number
  recordDate: string
  activityName?: string
  durationMinutes?: number
  calories?: number
  note?: string
}

export interface SleepRecord {
  id?: number
  userId?: number
  recordDate: string
  sleepHours?: number
  quality?: number
  note?: string
}

export const getBodyMetrics = () => request.get<any, { data: BodyMetricRecord[] }>('/health-records/body-metrics')
export const getBodyMetricsAll = () => request.get<any, { data: BodyMetricRecord[] }>('/health-records/body-metrics/all')
export const saveBodyMetric = (data: BodyMetricRecord) =>
  request.post<any, { data: BodyMetricRecord }>('/health-records/body-metrics', data)
export const deleteBodyMetric = (id: number) => request.delete(`/health-records/body-metrics/${id}`)

export const getExerciseRecords = () => request.get<any, { data: ExerciseRecord[] }>('/health-records/exercise')
export const getExerciseRecordsAll = () => request.get<any, { data: ExerciseRecord[] }>('/health-records/exercise/all')
export const saveExerciseRecord = (data: ExerciseRecord) =>
  request.post<any, { data: ExerciseRecord }>('/health-records/exercise', data)
export const deleteExerciseRecord = (id: number) => request.delete(`/health-records/exercise/${id}`)

export const getSleepRecords = () => request.get<any, { data: SleepRecord[] }>('/health-records/sleep')
export const getSleepRecordsAll = () => request.get<any, { data: SleepRecord[] }>('/health-records/sleep/all')
export const saveSleepRecord = (data: SleepRecord) =>
  request.post<any, { data: SleepRecord }>('/health-records/sleep', data)
export const deleteSleepRecord = (id: number) => request.delete(`/health-records/sleep/${id}`)
