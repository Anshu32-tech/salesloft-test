import apiClient from './authApi'
import type {
  RosterResponse,
  RosterRequest,
  RosterStatusResponse,
  PublishRequest,
  PublishResponse
} from '../types/roster.types'
import { setLastCorrelationId } from '../utils/correlationId'
import { trackActionSuccess, trackActionFailure } from '../hooks/useTelemetry'

export interface RosterSummary {
  rosterId: number
  weekStartDate: string
  facilityId: number
  facilityName?: string
  status: string
  shiftCount?: number
}

export async function listRosters(): Promise<RosterSummary[]> {
  try {
    const response = await apiClient.get<{ rosters: RosterSummary[] }>('/rosters')
    return response.data.rosters || []
  } catch {
    return []
  }
}

export async function getRosterByWeek(
  weekIdentifier: string,
  facilityId: string
): Promise<RosterResponse> {
  try {
    const response = await apiClient.get<RosterResponse>('/rosters/week', {
      params: {
        weekIdentifier,
        facilityId
      },
    })
    
    const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionSuccess('getRosterByWeek', correlationId)
    
    return response.data
  } catch (error: any) {
    const correlationId = error.response?.headers['x-correlation-id'] || error.response?.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionFailure('getRosterByWeek', error.message, correlationId)
    throw error
  }
}

export async function saveDraftRoster(
  request: RosterRequest
): Promise<RosterResponse> {
  try {
    const response = await apiClient.post<RosterResponse>('/rosters/draft/save', request)
    
    const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionSuccess('saveDraftRoster', correlationId)
    
    return response.data
  } catch (error: any) {
    const correlationId = error.response?.headers['x-correlation-id'] || error.response?.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionFailure('saveDraftRoster', error.message, correlationId)
    throw error
  }
}

export async function getRosterStatus(
  rosterId: number
): Promise<RosterStatusResponse> {
  try {
    const response = await apiClient.get<RosterStatusResponse>(`/rosters/${rosterId}/status`)
    
    const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionSuccess('getRosterStatus', correlationId)
    
    return response.data
  } catch (error: any) {
    const correlationId = error.response?.headers['x-correlation-id'] || error.response?.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionFailure('getRosterStatus', error.message, correlationId)
    throw error
  }
}

export async function publishRoster(
  rosterId: number,
  version: number
): Promise<PublishResponse> {
  const request: PublishRequest = {
    rosterId,
    version
  }

  try {
    const response = await apiClient.post<PublishResponse>(`/rosters/${rosterId}/publish`, request)
    
    const correlationId = response.headers['x-correlation-id'] || response.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionSuccess('publishRoster', correlationId)
    
    return response.data
  } catch (error: any) {
    const correlationId = error.response?.headers['x-correlation-id'] || error.response?.headers['X-Correlation-ID']
    if (correlationId) {
      setLastCorrelationId(correlationId)
    }
    trackActionFailure('publishRoster', error.message, correlationId)
    throw error
  }
}