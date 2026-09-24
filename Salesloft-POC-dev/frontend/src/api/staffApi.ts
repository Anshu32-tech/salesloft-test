import apiClient from './authApi'

export interface StaffCreateRequest {
  name: string
  contact: string
  role: string
  employmentStatus: string
}

export interface StaffResponse {
  id: number
  name: string
  contact: string
  role: string
  employmentStatus: string
  facilityId: number
  createdAt: string
  schedulingEligible: boolean
}

export interface StaffListResponse {
  staff: StaffResponse[]
  totalCount?: number
  page?: number
  size?: number
}

export interface StaffQueryParams {
  status?: string
  search?: string
  page?: number
  size?: number
}

export async function createStaff(request: StaffCreateRequest): Promise<StaffResponse> {
  const response = await apiClient.post<StaffResponse>('/staff', request)
  return response.data
}

export async function listStaff(params?: StaffQueryParams): Promise<StaffListResponse> {
  const queryParams = new URLSearchParams()
  if (params?.status) queryParams.append('status', params.status)
  if (params?.search) queryParams.append('search', params.search)
  if (params?.page !== undefined) queryParams.append('page', params.page.toString())
  if (params?.size !== undefined) queryParams.append('size', params.size.toString())

  const response = await apiClient.get<StaffListResponse>('/staff', { params: queryParams })
  return response.data
}

export async function updateStaff(staffId: number, data: StaffCreateRequest): Promise<StaffResponse> {
  const response = await apiClient.put<StaffResponse>(`/staff/${staffId}`, data)
  return response.data
}

export async function deactivateStaff(staffId: number): Promise<{ message: string; staffId: number; deactivatedAt: string; historicalDataRetained: boolean }> {
  const response = await apiClient.delete<{ message: string; staffId: number; deactivatedAt: string; historicalDataRetained: boolean }>(`/staff/${staffId}`)
  return response.data
}
