export interface ShiftChangeRequestCreate {
  shiftId: number
  reason: string
  requestedChangeDetails?: string
}

export interface ShiftDetails {
  shiftDate: string
  shiftTime: string
  role: string
}

export interface ShiftChangeRequestResponse {
  id: number
  shiftId: number
  staffId: number
  reason: string
  status: string
  submittedAt: string
  shiftDetails: ShiftDetails
}

export interface ShiftChangeRequestHistory {
  id: number
  shiftId: number
  reason: string
  status: string
  submittedAt: string
  reviewedAt: string | null
  reviewedBy: number | null
  shiftDetails: ShiftDetails
}

export interface ShiftChangeRequestHistoryResponse {
  requests: ShiftChangeRequestHistory[]
}