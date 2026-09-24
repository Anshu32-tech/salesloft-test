import apiClient from './authApi'
import { AuditFilters, AuditEntriesResponse } from '../types/audit.types'

// Audit endpoints live under /api, not /api/v1 (the shared client's default
// baseURL), so requests here override baseURL to '' and use the full path.
const AUDIT_ENTRIES_URL = '/api/audit/entries'

export async function retrieveAuditEntries(
  filters: AuditFilters,
  page: number = 0,
  size: number = 20
): Promise<AuditEntriesResponse> {
  const params = new URLSearchParams()

  if (filters.entityType) params.append('entityType', filters.entityType)
  if (filters.entityId) params.append('entityId', filters.entityId)
  if (filters.startDate) params.append('startDate', filters.startDate)
  if (filters.endDate) params.append('endDate', filters.endDate)
  if (filters.actorId) params.append('actorId', filters.actorId)
  if (filters.action) params.append('action', filters.action)
  params.append('page', page.toString())
  params.append('size', size.toString())

  try {
    const response = await apiClient.get<AuditEntriesResponse>(AUDIT_ENTRIES_URL, { params, baseURL: '' })
    return response.data
  } catch (error) {
    if (error instanceof Error) {
      // Interceptor formats errors as "HTTP <status>: <message>"
      if (error.message.includes('HTTP 404')) {
        return {
          content: [],
          page: 0,
          size,
          totalElements: 0,
          totalPages: 0
        }
      }
      if (error.message.includes('HTTP 400')) {
        throw new Error('Invalid filter parameters. Please check your input.')
      }
      if (error.message.includes('HTTP 403')) {
        throw new Error('Access denied. You do not have permission to view audit history.')
      }
      if (error.message.includes('HTTP 422')) {
        throw new Error('Filter values are outside the supported range.')
      }
      if (error.message.includes('HTTP 500')) {
        throw new Error('Server error. Please try again later.')
      }
    }
    throw error
  }
}
