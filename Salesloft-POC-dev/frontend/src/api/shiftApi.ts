import apiClient from './authApi'
import type { CreateShiftRequest, UpdateShiftRequest, ShiftAssignment, ShiftListResponse, DeleteShiftResponse } from '../types/shift.types'
import { trackActionSuccess, trackActionFailure } from '../hooks/useTelemetry'

export async function createShift(request: CreateShiftRequest): Promise<ShiftAssignment> {
  try {
    const response = await apiClient.post<ShiftAssignment>('/shifts', request)
    trackActionSuccess('createShift')
    return response.data
  } catch (error: any) {
    trackActionFailure('createShift', error.message)
    throw error
  }
}

export async function updateShift(id: string, request: UpdateShiftRequest): Promise<ShiftAssignment> {
  try {
    const response = await apiClient.put<ShiftAssignment>(`/shifts/${id}`, request)
    trackActionSuccess('updateShift')
    return response.data
  } catch (error: any) {
    trackActionFailure('updateShift', error.message)
    throw error
  }
}

export async function deleteShift(id: string): Promise<DeleteShiftResponse> {
  try {
    const response = await apiClient.delete<DeleteShiftResponse>(`/shifts/${id}`)
    trackActionSuccess('deleteShift')
    return response.data
  } catch (error: any) {
    trackActionFailure('deleteShift', error.message)
    throw error
  }
}

export async function listShifts(weekStart: string, weekEnd: string, facilityId?: number): Promise<ShiftListResponse> {
  const queryParams = new URLSearchParams()
  queryParams.append('weekStart', weekStart)
  queryParams.append('weekEnd', weekEnd)
  if (facilityId !== undefined) {
    queryParams.append('facilityId', facilityId.toString())
  }

  try {
    const response = await apiClient.get<ShiftListResponse>('/shifts', { params: queryParams })
    trackActionSuccess('listShifts')
    return response.data
  } catch (error: any) {
    trackActionFailure('listShifts', error.message)
    throw error
  }
}

export async function getShift(id: string): Promise<ShiftAssignment> {
  try {
    const response = await apiClient.get<ShiftAssignment>(`/shifts/${id}`)
    trackActionSuccess('getShift')
    return response.data
  } catch (error: any) {
    trackActionFailure('getShift', error.message)
    throw error
  }
}
