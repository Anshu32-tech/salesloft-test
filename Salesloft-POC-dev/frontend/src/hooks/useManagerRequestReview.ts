import { useState, useEffect, useCallback } from 'react'
import { getPendingRequests, approveRequest, rejectRequest } from '../api/shiftRequestReviewApi'
import type { PendingShiftRequest, RequestDecisionResponse } from '../types/shiftRequestReview.types'

interface UseManagerRequestReviewResult {
  requests: PendingShiftRequest[]
  isLoading: boolean
  error: string | null
  selectedRequest: PendingShiftRequest | null
  selectRequest: (request: PendingShiftRequest | null) => void
  refreshRequests: () => Promise<void>
  handleApprove: (requestId: number, decisionNotes?: string) => Promise<RequestDecisionResponse>
  handleReject: (requestId: number, decisionNotes?: string) => Promise<RequestDecisionResponse>
}

export function useManagerRequestReview(
  facilityId?: number,
  statusFilter?: string
): UseManagerRequestReviewResult {
  const [requests, setRequests] = useState<PendingShiftRequest[]>([])
  const [isLoading, setIsLoading] = useState<boolean>(true)
  const [error, setError] = useState<string | null>(null)
  const [selectedRequest, setSelectedRequest] = useState<PendingShiftRequest | null>(null)

  const fetchRequests = useCallback(async () => {
    setIsLoading(true)
    setError(null)
    try {
      const response = await getPendingRequests(facilityId, statusFilter)
      setRequests(response.requests)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to load pending requests'
      setError(errorMessage)
      setRequests([])
    } finally {
      setIsLoading(false)
    }
  }, [facilityId, statusFilter])

  useEffect(() => {
    fetchRequests()
  }, [fetchRequests])

  const selectRequest = useCallback((request: PendingShiftRequest | null) => {
    setSelectedRequest(request)
  }, [])

  const refreshRequests = useCallback(async () => {
    await fetchRequests()
  }, [fetchRequests])

  const handleApprove = useCallback(async (requestId: number, decisionNotes?: string): Promise<RequestDecisionResponse> => {
    try {
      const response = await approveRequest(requestId, decisionNotes)
      await refreshRequests()
      setSelectedRequest(null)
      return response
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to approve request'
      throw new Error(errorMessage)
    }
  }, [refreshRequests])

  const handleReject = useCallback(async (requestId: number, decisionNotes?: string): Promise<RequestDecisionResponse> => {
    try {
      const response = await rejectRequest(requestId, decisionNotes)
      await refreshRequests()
      setSelectedRequest(null)
      return response
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to reject request'
      throw new Error(errorMessage)
    }
  }, [refreshRequests])

  return {
    requests,
    isLoading,
    error,
    selectedRequest,
    selectRequest,
    refreshRequests,
    handleApprove,
    handleReject
  }
}