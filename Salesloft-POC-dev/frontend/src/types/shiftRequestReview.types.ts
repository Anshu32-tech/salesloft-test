export interface PendingShiftRequest {
  requestId: number
  status: string
  requesterStaffId: number
  requesterName: string
  shiftId: number
  shiftDate: string
  shiftStartTime: string
  shiftEndTime: string
  requestType: string
  requestNotes: string
  submittedAt: string
}

export interface PendingRequestsResponse {
  requests: PendingShiftRequest[]
}

export interface ApproveRequestPayload {
  decisionNotes?: string
}

export interface RejectRequestPayload {
  decisionNotes?: string
}

export interface RequestDecisionResponse {
  requestId: number
  status: string
  approvedByManagerId?: number
  rejectedByManagerId?: number
  approvedAt?: string
  rejectedAt?: string
  decisionNotes: string
  shiftUpdateApplied?: boolean
}