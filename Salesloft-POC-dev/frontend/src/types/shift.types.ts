export interface ShiftAssignment {
  id: string
  staffId: number
  staffName: string
  facilityId: number
  startTime: string
  endTime: string
  weeklyRosterId: string | null
  createdAt: string
  createdBy: number
  updatedAt: string | null
  updatedBy: number | null
}

export interface CreateShiftRequest {
  staffId: number
  facilityId: number
  startTime: string
  endTime: string
  weeklyRosterId?: string
}

export interface UpdateShiftRequest {
  staffId: number
  facilityId: number
  startTime: string
  endTime: string
  weeklyRosterId?: string
}

export interface ShiftListResponse {
  shifts: ShiftAssignment[]
  weekStart: string
  weekEnd: string
}

export interface DeleteShiftResponse {
  message: string
  deletedId: string
}