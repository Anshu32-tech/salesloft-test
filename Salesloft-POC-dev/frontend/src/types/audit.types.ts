export interface AuditEntry {
  id: number
  timestamp: string
  actor: string
  actionType: string
  entityType: string
  entityIdentifier: string
  resultStatus: string
  contextualSummary: string
}

export interface AuditEntriesResponse {
  content: AuditEntry[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface AuditFilters {
  entityType?: string
  entityId?: string
  startDate?: string
  endDate?: string
  actorId?: string
  action?: string
}