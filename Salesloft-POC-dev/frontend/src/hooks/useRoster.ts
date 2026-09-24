import { useState, useCallback } from 'react'
import {
  getRosterByWeek,
  saveDraftRoster,
  getRosterStatus,
  publishRoster
} from '../api/rosterApi'
import type {
  RosterResponse,
  RosterRequest,
  RosterStatusResponse,
  PublishResponse
} from '../types/roster.types'

interface UseRosterReturn {
  roster: RosterResponse | null
  rosterStatus: RosterStatusResponse | null
  isLoading: boolean
  isSaving: boolean
  isPublishing: boolean
  error: string | null
  hasUnsavedChanges: boolean
  fetchRoster: (weekIdentifier: string, facilityId: string) => Promise<void>
  saveDraft: (request: RosterRequest) => Promise<void>
  fetchStatus: (rosterId: number) => Promise<void>
  publish: (rosterId: number, version: number) => Promise<PublishResponse>
  setHasUnsavedChanges: (value: boolean) => void
  clearError: () => void
}

export function useRoster(): UseRosterReturn {
  const [roster, setRoster] = useState<RosterResponse | null>(null)
  const [rosterStatus, setRosterStatus] = useState<RosterStatusResponse | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [isSaving, setIsSaving] = useState(false)
  const [isPublishing, setIsPublishing] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [hasUnsavedChanges, setHasUnsavedChanges] = useState(false)

  const fetchRoster = useCallback(async (weekIdentifier: string, facilityId: string) => {
    setIsLoading(true)
    setError(null)
    try {
      const data = await getRosterByWeek(weekIdentifier, facilityId)
      if (!data.assignments) {
        data.assignments = []
      }
      setRoster(data)
      setHasUnsavedChanges(false)
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || (err instanceof Error ? err.message : 'Failed to fetch roster')
      setError(errorMessage)
      if (errorMessage.includes('No roster found')) {
        setRoster(null)
      }
    } finally {
      setIsLoading(false)
    }
  }, [])

  const saveDraft = useCallback(async (request: RosterRequest) => {
    setIsSaving(true)
    setError(null)
    const previousRoster = roster
    try {
      const data = await saveDraftRoster(request)
      if (!data.assignments) {
        data.assignments = []
      }
      setRoster(data)
      setHasUnsavedChanges(false)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to save draft'
      setError(errorMessage)
      if (previousRoster) {
        setRoster(previousRoster)
      }
      throw err
    } finally {
      setIsSaving(false)
    }
  }, [roster])

  const fetchStatus = useCallback(async (rosterId: number) => {
    setError(null)
    try {
      const data = await getRosterStatus(rosterId)
      setRosterStatus(data)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to fetch roster status'
      setError(errorMessage)
    }
  }, [])

  const publish = useCallback(async (rosterId: number, version: number): Promise<PublishResponse> => {
    setIsPublishing(true)
    setError(null)
    try {
      const data = await publishRoster(rosterId, version)
      if (roster) {
        setRoster({
          ...roster,
          status: data.status,
          version: data.version,
          updatedAt: data.publishedAt
        })
      }
      return data
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to publish roster'
      setError(errorMessage)
      throw err
    } finally {
      setIsPublishing(false)
    }
  }, [roster])

  const clearError = useCallback(() => {
    setError(null)
  }, [])

  return {
    roster,
    rosterStatus,
    isLoading,
    isSaving,
    isPublishing,
    error,
    hasUnsavedChanges,
    fetchRoster,
    saveDraft,
    fetchStatus,
    publish,
    setHasUnsavedChanges,
    clearError
  }
}