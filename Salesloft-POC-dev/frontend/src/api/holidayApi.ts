import apiClient from './authApi'
import type {
  HolidayCreateRequest,
  HolidayUpdateRequest,
  HolidayResponse,
  HolidayListResponse,
  HolidayFilters,
  HolidayUploadResponse
} from '../types/holiday.types'

// Reference-data endpoints live under /api, not /api/v1 (the shared client's
// default baseURL), so requests here override baseURL to '' and use the
// full path.
const HOLIDAYS_BASE = '/api/reference-data/holidays'

export async function createHoliday(request: HolidayCreateRequest): Promise<HolidayResponse> {
  const response = await apiClient.post<HolidayResponse>(HOLIDAYS_BASE, request, { baseURL: '' })
  return response.data
}

export async function updateHoliday(id: number, request: HolidayUpdateRequest): Promise<HolidayResponse> {
  const response = await apiClient.put<HolidayResponse>(`${HOLIDAYS_BASE}/${id}`, request, { baseURL: '' })
  return response.data
}

export async function listHolidays(filters: HolidayFilters, page: number = 0, pageSize: number = 20): Promise<HolidayListResponse> {
  const params = new URLSearchParams()

  if (filters.facility_id) params.append('facility_id', filters.facility_id.toString())
  if (filters.region) params.append('region', filters.region)
  if (filters.date_from) params.append('date_from', filters.date_from)
  if (filters.date_to) params.append('date_to', filters.date_to)
  if (filters.effective_on) params.append('effective_on', filters.effective_on)
  params.append('page', page.toString())
  params.append('pageSize', pageSize.toString())

  const response = await apiClient.get<HolidayListResponse>(HOLIDAYS_BASE, { params, baseURL: '' })
  return response.data
}

export async function uploadHolidays(file: File, facilityId: number, region: string): Promise<HolidayUploadResponse> {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('facilityId', facilityId.toString())
  formData.append('region', region)

  const response = await apiClient.post<HolidayUploadResponse>(`${HOLIDAYS_BASE}/upload`, formData, { baseURL: '' })
  return response.data
}

export async function deleteHoliday(id: number): Promise<{ message: string; deleted_id: number }> {
  const response = await apiClient.delete<{ message: string; deleted_id: number }>(`${HOLIDAYS_BASE}/${id}`, { baseURL: '' })
  return response.data
}
