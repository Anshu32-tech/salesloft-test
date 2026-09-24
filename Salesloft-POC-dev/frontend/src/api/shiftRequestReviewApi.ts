import apiClient from './authApi'
import type {
  PendingRequestsResponse,
  ApproveRequestPayload,
  RejectRequestPayload,
  RequestDecisionResponse
} from '../types/shiftRequestReview.types'

export async function getPendingRequests(
  facilityId?: number,
  status?: string
): Promise<PendingRequestsResponse> {
  const params = new URLSearchParams()
  if (facilityId !== undefined) {
    params.append('facilityId', facilityId.toString())
  }
  if (status) {
    params.append('status', status)
  }

  const queryString = params.toString()
  const url = queryString ? `/shift-requests/pending?${queryString}` : '/shift-requests/pending'

  // Backend returns a plain array; wrap it to match PendingRequestsResponse shape
  const response = await apiClient.get<unknown>(
    url
  )

  const data = response.data
  if (Array.isArray(data)) {
    return { requests: data } as PendingRequestsResponse
  }
  return data as PendingRequestsResponse
}

export async function approveRequest(
  requestId: number,
  decisionNotes?: string
): Promise<RequestDecisionResponse> {
  const payload: ApproveRequestPayload = {}
  if (decisionNotes) {
    payload.decisionNotes = decisionNotes
  }

  const response = await apiClient.post<RequestDecisionResponse>(
    `/shift-requests/${requestId}/approve`,
    payload
  )
  
  return response.data
}

export async function rejectRequest(
  requestId: number,
  decisionNotes?: string
): Promise<RequestDecisionResponse> {
  const payload: RejectRequestPayload = {}
  if (decisionNotes) {
    payload.decisionNotes = decisionNotes
  }

  const response = await apiClient.post<RequestDecisionResponse>(
    `/shift-requests/${requestId}/reject`,
    payload
  )
  
  return response.data
}