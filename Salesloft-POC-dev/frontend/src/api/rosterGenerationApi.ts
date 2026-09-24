import apiClient from './authApi'
import type {
  RosterGenerationRequest,
  RosterGenerationResponse
} from '../types/rosterGeneration.types'

export async function generateRoster(
  request: RosterGenerationRequest
): Promise<RosterGenerationResponse> {
  const response = await apiClient.post<RosterGenerationResponse>(
    '/rosters/generate',
    request,
    { timeout: 120000 }
  )
  
  if (!response.data.generatedAssignments) {
    response.data.generatedAssignments = []
  }
  if (!response.data.unfilledShifts) {
    response.data.unfilledShifts = []
  }
  if (!response.data.unresolvedWarnings) {
    response.data.unresolvedWarnings = []
  }
  if (!response.data.holidayWarnings) {
    response.data.holidayWarnings = []
  }
  
  return response.data
}