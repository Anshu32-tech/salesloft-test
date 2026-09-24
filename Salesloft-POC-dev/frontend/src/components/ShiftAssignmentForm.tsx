import { useState, useEffect } from 'react'
import { listStaff } from '../api/staffApi'
import type { CreateShiftRequest, UpdateShiftRequest, ShiftAssignment } from '../types/shift.types'
import type { StaffResponse } from '../types/staff.types'

interface ShiftAssignmentFormProps {
  shift?: ShiftAssignment
  facilityId: number
  prefilledDate?: string
  prefilledStaffId?: number
  onSubmit: (request: CreateShiftRequest | UpdateShiftRequest) => Promise<void>
  onCancel: () => void
  isLoading: boolean
}

function ShiftAssignmentForm({ shift, facilityId, prefilledDate, prefilledStaffId, onSubmit, onCancel, isLoading }: ShiftAssignmentFormProps) {
  const [staffList, setStaffList] = useState<StaffResponse[]>([])
  const [staffId, setStaffId] = useState<number>(shift?.staffId || prefilledStaffId || 0)
  const [startTime, setStartTime] = useState<string>(shift?.startTime ? shift.startTime.slice(0, 16) : prefilledDate ? `${prefilledDate}T09:00` : '')
  const [endTime, setEndTime] = useState<string>(shift?.endTime ? shift.endTime.slice(0, 16) : prefilledDate ? `${prefilledDate}T17:00` : '')
  const [weeklyRosterId, setWeeklyRosterId] = useState<string>(shift?.weeklyRosterId || '')
  const [validationError, setValidationError] = useState<string | null>(null)
  const [submitError, setSubmitError] = useState<string | null>(null)
  const [loadingStaff, setLoadingStaff] = useState<boolean>(true)

  useEffect(() => {
    const fetchStaff = async () => {
      setLoadingStaff(true)
      try {
        const response = await listStaff()
        const eligibleStaff = response.staff.filter((s: any) => s.schedulingEligible || s.employmentStatus === 'ACTIVE' || s.employment_status === 'ACTIVE')
        setStaffList(eligibleStaff)
      } catch (error) {
        console.error('Failed to load staff:', error)
      } finally {
        setLoadingStaff(false)
      }
    }
    fetchStaff()
  }, [])

  const validateForm = (): boolean => {
    setValidationError(null)

    if (!staffId || staffId === 0) {
      setValidationError('Please select a staff member')
      return false
    }

    if (!startTime) {
      setValidationError('Please enter a start time')
      return false
    }

    if (!endTime) {
      setValidationError('Please enter an end time')
      return false
    }

    const start = new Date(startTime)
    const end = new Date(endTime)

    if (start >= end) {
      setValidationError('Start time must be before end time')
      return false
    }

    return true
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    
    if (!validateForm()) {
      return
    }

    setSubmitError(null)

    const request: CreateShiftRequest | UpdateShiftRequest = {
      staffId,
      facilityId,
      startTime: startTime,
      endTime: endTime,
      weeklyRosterId: weeklyRosterId || undefined
    }

    try {
      await onSubmit(request)
    } catch (error) {
      if (error instanceof Error) {
        setSubmitError(error.message)
      } else {
        setSubmitError('Failed to save shift assignment')
      }
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.formCard}>
        <h2 style={styles.title}>{shift ? 'Edit Shift Assignment' : 'Create Shift Assignment'}</h2>

        {(validationError || submitError) && (
          <div style={styles.errorBanner} role="alert">
            {validationError || submitError}
          </div>
        )}

        <form onSubmit={handleSubmit} style={styles.form}>
          <div style={styles.formGroup}>
            <label htmlFor="staffId" style={styles.label}>
              Staff Member <span style={styles.required}>*</span>
            </label>
            {loadingStaff ? (
              <div style={styles.loadingText}>Loading staff members...</div>
            ) : (
              <select
                id="staffId"
                value={staffId}
                onChange={(e) => setStaffId(Number(e.target.value))}
                style={styles.select}
                disabled={isLoading}
                required
                aria-required="true"
              >
                <option value={0}>Select a staff member</option>
                {staffList.map(staff => (
                  <option key={staff.id} value={staff.id}>
                    {staff.name} - {staff.role}
                  </option>
                ))}
              </select>
            )}
            {staffList.length === 0 && !loadingStaff && (
              <div style={styles.helperText}>No active, scheduling-eligible staff members available</div>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="startTime" style={styles.label}>
              Start Time <span style={styles.required}>*</span>
            </label>
            <input
              type="datetime-local"
              id="startTime"
              value={startTime}
              onChange={(e) => setStartTime(e.target.value)}
              style={styles.input}
              disabled={isLoading}
              required
              aria-required="true"
            />
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="endTime" style={styles.label}>
              End Time <span style={styles.required}>*</span>
            </label>
            <input
              type="datetime-local"
              id="endTime"
              value={endTime}
              onChange={(e) => setEndTime(e.target.value)}
              style={styles.input}
              disabled={isLoading}
              required
              aria-required="true"
            />
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="weeklyRosterId" style={styles.label}>
              Weekly Roster ID (Optional)
            </label>
            <input
              type="text"
              id="weeklyRosterId"
              value={weeklyRosterId}
              onChange={(e) => setWeeklyRosterId(e.target.value)}
              style={styles.input}
              disabled={isLoading}
              placeholder="Enter roster ID if applicable"
            />
          </div>

          <div style={styles.formGroup}>
            <label style={styles.label}>Facility</label>
            <div style={styles.readOnlyField}>Facility ID: {facilityId}</div>
          </div>

          <div style={styles.buttonGroup}>
            <button
              type="button"
              onClick={onCancel}
              style={styles.cancelButton}
              disabled={isLoading}
            >
              Cancel
            </button>
            <button
              type="submit"
              style={styles.submitButton}
              disabled={isLoading || loadingStaff || staffList.length === 0}
            >
              {isLoading ? 'Saving...' : shift ? 'Update Shift' : 'Create Shift'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

const styles = {
  container: {
    maxWidth: '600px',
    margin: '0 auto'
  },
  formCard: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: '700' as const,
    color: '#1f2937',
    marginBottom: '1.5rem'
  },
  errorBanner: {
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    padding: '0.75rem 1rem',
    borderRadius: '6px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  form: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.25rem'
  },
  formGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem'
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#374151'
  },
  required: {
    color: '#dc2626'
  },
  input: {
    padding: '0.625rem 0.75rem',
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    boxSizing: 'border-box' as const
  },
  select: {
    padding: '0.625rem 0.75rem',
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    backgroundColor: 'white',
    cursor: 'pointer',
    boxSizing: 'border-box' as const
  },
  readOnlyField: {
    padding: '0.625rem 0.75rem',
    fontSize: '0.875rem',
    backgroundColor: '#f9fafb',
    border: '1px solid #e5e7eb',
    borderRadius: '6px',
    color: '#6b7280'
  },
  helperText: {
    fontSize: '0.75rem',
    color: '#6b7280'
  },
  loadingText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    padding: '0.625rem 0.75rem'
  },
  buttonGroup: {
    display: 'flex',
    gap: '0.75rem',
    justifyContent: 'flex-end',
    marginTop: '0.5rem'
  },
  cancelButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#374151',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  submitButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  }
}

export default ShiftAssignmentForm