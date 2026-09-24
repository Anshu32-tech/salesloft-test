export interface AssignmentResponse {
  assignmentId: number
  staffId: number
  shiftTemplateId: number
  dayOfWeek: string
  startTime: string
  endTime: string
}

export interface RosterResponse {
  rosterId: number
  weekIdentifier: string
  facilityId: number
  status: string
  version: number
  assignments: AssignmentResponse[]
  createdAt: string
  updatedAt: string
  lastModifiedBy: number
}

export interface AssignmentRequest {
  assignmentId: number | null
  staffId: number
  shiftTemplateId: number
  dayOfWeek: string
  startTime: string
  endTime: string
}

export interface RosterRequest {
  rosterId: number | null
  weekIdentifier: string
  facilityId: number
  version: number
  assignments: AssignmentRequest[]
}

export interface StatusHistoryEntry {
  status: string
  changedAt: string
  changedBy: number
}

export interface RosterStatusResponse {
  rosterId: number
  status: string
  version: number
  statusHistory: StatusHistoryEntry[]
}

export interface PublishRequest {
  rosterId: number
  version: number
}

export interface PublishResponse {
  rosterId: number
  status: string
  version: number
  publishedAt: string
  publishedBy: number
}
