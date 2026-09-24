import apiClient from './authApi'
import type { 
  ShiftChangeRequestCreate, 
  ShiftChangeRequestResponse, 
  ShiftChangeRequestHistoryResponse 
} from '../types/shiftRequest.types'

export async function createShiftRequest(
  requestData: ShiftChangeRequestCreate
): Promise<ShiftChangeRequestResponse> {
  const response = await apiClient.post<ShiftChangeRequestResponse>(
    '/shift-requests',
    requestData
  )
  
  return response.data
}

export async function getMyShiftRequests(): Promise<ShiftChangeRequestHistoryResponse> {
  const response = await apiClient.get<ShiftChangeRequestHistoryResponse>(
    '/shift-requests/my-requests'
  )
  
  return response.data
}