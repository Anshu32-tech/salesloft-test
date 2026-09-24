import { useState, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { listShifts as listShiftsApi } from '../api/shiftApi'
import type { ShiftAssignment } from '../types/shift.types'

interface UseShiftsReturn {
  shifts: ShiftAssignment[]
  isLoading: boolean
  error: string | null
  weekStart: string
  weekEnd: string
  fetchShifts: (weekStart: string, weekEnd: string, facilityId?: number) => Promise<void>
  refetch: () => Promise<void>
  setWeek: (weekStart: string, weekEnd: string) => void
}

export function useShifts(initialWeekStart?: string, initialWeekEnd?: string): UseShiftsReturn {
  const [shifts, setShifts] = useState<ShiftAssignment[]>([])
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)
  const [weekStart, setWeekStart] = useState<string>(initialWeekStart || '')
  const [weekEnd, setWeekEnd] = useState<string>(initialWeekEnd || '')
  const navigate = useNavigate()

  const fetchShifts = useCallback(async (start: string, end: string, facilityId?: number) => {
    setIsLoading(true)
    setError(null)
    try {
      const response = await listShiftsApi(start, end, facilityId)
      setShifts(response.shifts)
      setWeekStart(response.weekStart)
      setWeekEnd(response.weekEnd)
    } catch (err) {
      if (err instanceof Error) {
        if (err.message.includes('403') || err.message.includes('Forbidden')) {
          navigate('/access-denied')
        } else {
          setError(err.message)
        }
      } else {
        setError('Failed to load shift assignments')
      }
    } finally {
      setIsLoading(false)
    }
  }, [navigate])

  const refetch = useCallback(async () => {
    if (weekStart && weekEnd) {
      await fetchShifts(weekStart, weekEnd)
    }
  }, [weekStart, weekEnd, fetchShifts])

  const setWeek = useCallback((start: string, end: string) => {
    setWeekStart(start)
    setWeekEnd(end)
  }, [])

  return {
    shifts,
    isLoading,
    error,
    weekStart,
    weekEnd,
    fetchShifts,
    refetch,
    setWeek
  }
}