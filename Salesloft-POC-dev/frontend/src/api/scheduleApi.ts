import apiClient from './authApi'
import type { ScheduleListResponse, ScheduleResponse } from '../types/schedule.types'

export async function getMySchedule(startDate?: string, endDate?: string): Promise<ScheduleResponse> {
  const params = new URLSearchParams()
  if (startDate) {
    params.append('startDate', startDate)
  }
  if (endDate) {
    params.append('endDate', endDate)
  }

  const url = `/schedule/my-upcoming-shifts${params.toString() ? `?${params.toString()}` : ''}`

  const response = await apiClient.get<ScheduleResponse>(url)
  
  return response.data
}