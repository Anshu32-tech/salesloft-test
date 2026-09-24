export interface StaffCreateRequest {
  name: string
  contact: string
  role: string
  employmentStatus: string
}

export interface StaffUpdateRequest {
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

export interface StaffDeactivateResponse {
  message: string
  staffId: number
  deactivatedAt: string
  historicalDataRetained: boolean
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