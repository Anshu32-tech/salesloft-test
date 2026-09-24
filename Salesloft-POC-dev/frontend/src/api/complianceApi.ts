import apiClient from './authApi'
import type { ComplianceResult, ComplianceError } from '../types/compliance.types'

// facilityId is retained in the signature for backward compatibility with existing
// callers, but the roster-scoped compliance endpoint derives facility from the roster
// itself, so it's unused here.
export async function getComplianceResults(rosterId: number, _facilityId: number, _weekStartDate: string = ''): Promise<ComplianceResult> {
  try {
    const response = await apiClient.get<ComplianceResult>(`/rosters/${rosterId}/compliance`)
    if (!response.data.violations) {
      response.data.violations = []
    }
    return response.data
  } catch (error: any) {
    const statusCode = error.response?.status
    const message = error.response?.data?.message || error.message || 'Compliance check failed'
    
    const complianceError: ComplianceError = {
      message,
      statusCode
    }
    
    if (statusCode === 404) {
      complianceError.message = 'Roster not found'
    } else if (statusCode === 500) {
      complianceError.message = 'Compliance check service failure'
    }
    
    throw complianceError
  }
}