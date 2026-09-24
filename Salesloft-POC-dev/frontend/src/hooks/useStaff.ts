import { useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { createStaff as createStaffApi, listStaff as listStaffApi, updateStaff as updateStaffApi, deactivateStaff as deactivateStaffApi } from '../api/staffApi'
import type { StaffCreateRequest, StaffResponse, StaffQueryParams } from '../types/staff.types'

interface UseStaffReturn {
  staff: StaffResponse[]
  isLoading: boolean
  error: string | null
  createStaff: (request: StaffCreateRequest) => Promise<void>
  listStaff: (params?: StaffQueryParams) => Promise<void>
  refreshStaffList: () => Promise<void>
  updateStaff: (staffId: number, data: StaffCreateRequest) => Promise<void>
  deactivateStaff: (staffId: number) => Promise<{ message: string; staffId: number; deactivatedAt: string; historicalDataRetained: boolean }>
}

export function useStaff(): UseStaffReturn {
  const [staff, setStaff] = useState<StaffResponse[]>([])
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)
  const navigate = useNavigate()

  const listStaff = useCallback(async (params?: StaffQueryParams) => {
    setIsLoading(true)
    setError(null)
    try {
      const response = await listStaffApi(params)
      setStaff(response.staff)
    } catch (err) {
      if (err instanceof Error) {
        if (err.message.includes('403') || err.message.includes('Forbidden')) {
          navigate('/access-denied')
        } else {
          setError(err.message)
        }
      } else {
        setError('Failed to load staff members')
      }
    } finally {
      setIsLoading(false)
    }
  }, [navigate])

  const refreshStaffList = useCallback(async () => {
    await listStaff()
  }, [listStaff])

  const createStaff = useCallback(async (request: StaffCreateRequest) => {
    setIsLoading(true)
    setError(null)
    try {
      await createStaffApi(request)
      await refreshStaffList()
    } catch (err) {
      if (err instanceof Error) {
        if (err.message.includes('403') || err.message.includes('Forbidden')) {
          navigate('/access-denied')
        } else {
          setError(err.message)
        }
      } else {
        setError('Failed to create staff member')
      }
      throw err
    } finally {
      setIsLoading(false)
    }
  }, [navigate, refreshStaffList])

  const updateStaff = useCallback(async (staffId: number, data: StaffCreateRequest) => {
    setIsLoading(true)
    setError(null)
    try {
      await updateStaffApi(staffId, data)
      await refreshStaffList()
    } catch (err) {
      if (err instanceof Error) {
        if (err.message.includes('403') || err.message.includes('Forbidden')) {
          navigate('/access-denied')
        } else {
          setError(err.message)
        }
      } else {
        setError('Failed to update staff member')
      }
      throw err
    } finally {
      setIsLoading(false)
    }
  }, [navigate, refreshStaffList])

  const deactivateStaff = useCallback(async (staffId: number) => {
    setIsLoading(true)
    setError(null)
    try {
      const response = await deactivateStaffApi(staffId)
      await refreshStaffList()
      return response
    } catch (err) {
      if (err instanceof Error) {
        if (err.message.includes('403') || err.message.includes('Forbidden')) {
          navigate('/access-denied')
        } else {
          setError(err.message)
        }
      } else {
        setError('Failed to deactivate staff member')
      }
      throw err
    } finally {
      setIsLoading(false)
    }
  }, [navigate, refreshStaffList])

  useEffect(() => {
    listStaff()
  }, [listStaff])

  return {
    staff,
    isLoading,
    error,
    createStaff,
    listStaff,
    refreshStaffList,
    updateStaff,
    deactivateStaff
  }
}
