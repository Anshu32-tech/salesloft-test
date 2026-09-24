import { useState, useEffect } from 'react'
import { useAuth } from '../hooks/useAuth'
import { useShifts } from '../hooks/useShifts'
import { createShift, updateShift, deleteShift } from '../api/shiftApi'
import { listStaff } from '../api/staffApi'
import WeeklyScheduleEditor from '../components/WeeklyScheduleEditor'
import ShiftAssignmentForm from '../components/ShiftAssignmentForm'
import DeleteShiftModal from '../components/DeleteShiftModal'
import type { ShiftAssignment, CreateShiftRequest, UpdateShiftRequest } from '../types/shift.types'
import type { StaffResponse } from '../types/staff.types'

function ShiftManagementPage() {
  const { user } = useAuth()
  const facilityId = user?.facilityScope?.facilityId || 0
  
  const [currentWeekStart, setCurrentWeekStart] = useState<string>('')
  const [currentWeekEnd, setCurrentWeekEnd] = useState<string>('')
  
  const { shifts, isLoading, error, fetchShifts, refetch } = useShifts()
  
  const [showForm, setShowForm] = useState(false)
  const [editingShift, setEditingShift] = useState<ShiftAssignment | null>(null)
  const [prefilledDate, setPrefilledDate] = useState<string | undefined>(undefined)
  const [prefilledStaffId, setPrefilledStaffId] = useState<number | undefined>(undefined)
  
  const [showDeleteModal, setShowDeleteModal] = useState(false)
  const [deletingShift, setDeletingShift] = useState<ShiftAssignment | null>(null)
  
  const [staffList, setStaffList] = useState<StaffResponse[]>([])
  const [successMessage, setSuccessMessage] = useState<string | null>(null)
  const [formLoading, setFormLoading] = useState(false)

  useEffect(() => {
    const fetchStaffMembers = async () => {
      try {
        const response = await listStaff()
        setStaffList(response.staff || [])
      } catch (err) {
        console.error('Failed to load staff list for shift management:', err)
      }
    }
    fetchStaffMembers()
  }, [])

  useEffect(() => {
    const today = new Date()
    const dayOfWeek = today.getDay()
    const diff = today.getDate() - dayOfWeek + (dayOfWeek === 0 ? -6 : 1)
    const monday = new Date(today.setDate(diff))
    const sunday = new Date(monday)
    sunday.setDate(monday.getDate() + 6)
    
    const weekStart = monday.toISOString().split('T')[0]
    const weekEnd = sunday.toISOString().split('T')[0]
    
    setCurrentWeekStart(weekStart)
    setCurrentWeekEnd(weekEnd)
    
    if (facilityId) {
      fetchShifts(weekStart, weekEnd, facilityId)
    }
  }, [facilityId, fetchShifts])

  const handlePreviousWeek = () => {
    const start = new Date(currentWeekStart)
    start.setDate(start.getDate() - 7)
    const end = new Date(currentWeekEnd)
    end.setDate(end.getDate() - 7)
    
    const newStart = start.toISOString().split('T')[0]
    const newEnd = end.toISOString().split('T')[0]
    
    setCurrentWeekStart(newStart)
    setCurrentWeekEnd(newEnd)
    fetchShifts(newStart, newEnd, facilityId)
  }

  const handleNextWeek = () => {
    const start = new Date(currentWeekStart)
    start.setDate(start.getDate() + 7)
    const end = new Date(currentWeekEnd)
    end.setDate(end.getDate() + 7)
    
    const newStart = start.toISOString().split('T')[0]
    const newEnd = end.toISOString().split('T')[0]
    
    setCurrentWeekStart(newStart)
    setCurrentWeekEnd(newEnd)
    fetchShifts(newStart, newEnd, facilityId)
  }

  const handleCreateShift = (date?: string, staffId?: number) => {
    setEditingShift(null)
    setPrefilledDate(date)
    setPrefilledStaffId(staffId)
    setShowForm(true)
  }

  const handleEditShift = (shift: ShiftAssignment) => {
    setEditingShift(shift)
    setPrefilledDate(undefined)
    setPrefilledStaffId(undefined)
    setShowForm(true)
  }

  const handleFormSubmit = async (request: CreateShiftRequest | UpdateShiftRequest) => {
    setFormLoading(true)
    try {
      if (editingShift) {
        await updateShift(editingShift.id, request as UpdateShiftRequest)
        setSuccessMessage('Shift assignment updated successfully')
      } else {
        await createShift(request as CreateShiftRequest)
        setSuccessMessage('Shift assignment created successfully')
      }
      setShowForm(false)
      setEditingShift(null)
      setPrefilledDate(undefined)
      setPrefilledStaffId(undefined)
      await refetch()
      setTimeout(() => setSuccessMessage(null), 5000)
    } finally {
      setFormLoading(false)
    }
  }

  const handleDeleteShift = (shift: ShiftAssignment) => {
    setDeletingShift(shift)
    setShowDeleteModal(true)
  }

  const handleDeleteConfirm = async (shiftId: string) => {
    setFormLoading(true)
    try {
      await deleteShift(shiftId)
      setSuccessMessage('Shift assignment deleted successfully')
      setShowDeleteModal(false)
      setDeletingShift(null)
      await refetch()
      setTimeout(() => setSuccessMessage(null), 5000)
    } catch (error) {
      if (error instanceof Error) {
        setSuccessMessage(null)
        alert(`Failed to delete shift: ${error.message}`)
      }
    } finally {
      setFormLoading(false)
    }
  }

  const formatWeekRange = (start: string, end: string): string => {
    if (!start || !end) return ''
    const startDate = new Date(start)
    const endDate = new Date(end)
    return `${startDate.toLocaleDateString('en-US', { month: 'short', day: 'numeric' })} - ${endDate.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })}`
  }

  if (showForm) {
    return (
      <div style={styles.container}>
        <ShiftAssignmentForm
          shift={editingShift || undefined}
          facilityId={facilityId}
          prefilledDate={prefilledDate}
          prefilledStaffId={prefilledStaffId}
          onSubmit={handleFormSubmit}
          onCancel={() => {
            setShowForm(false)
            setEditingShift(null)
            setPrefilledDate(undefined)
            setPrefilledStaffId(undefined)
          }}
          isLoading={formLoading}
        />
      </div>
    )
  }

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Shift Management</h1>
        <button
          onClick={() => handleCreateShift()}
          style={styles.addButton}
          aria-label="Create new shift assignment"
        >
          + Create Shift
        </button>
      </div>

      {successMessage && (
        <div style={styles.successBanner} role="alert">
          {successMessage}
        </div>
      )}

      {error && (
        <div style={styles.errorBanner} role="alert">
          {error}
        </div>
      )}

      <div style={styles.weekNavigation}>
        <button
          onClick={handlePreviousWeek}
          style={styles.navButton}
          aria-label="Previous week"
        >
          ← Previous Week
        </button>
        <div style={styles.weekLabel}>
          {formatWeekRange(currentWeekStart, currentWeekEnd)}
        </div>
        <button
          onClick={handleNextWeek}
          style={styles.navButton}
          aria-label="Next week"
        >
          Next Week →
        </button>
      </div>

      {isLoading && (
        <div style={styles.loadingContainer}>
          <div style={styles.loadingText}>Loading shift assignments...</div>
        </div>
      )}

      {!isLoading && (
        <WeeklyScheduleEditor
          shifts={shifts}
          staffList={staffList}
          weekStart={currentWeekStart}
          weekEnd={currentWeekEnd}
          onEditShift={handleEditShift}
          onCreateShift={handleCreateShift}
          onDeleteShift={handleDeleteShift}
        />
      )}

      {showDeleteModal && deletingShift && (
        <DeleteShiftModal
          shift={deletingShift}
          onConfirm={handleDeleteConfirm}
          onCancel={() => {
            setShowDeleteModal(false)
            setDeletingShift(null)
          }}
          isLoading={formLoading}
        />
      )}
    </div>
  )
}

const styles = {
  container: {
    maxWidth: '1400px',
    margin: '0 auto',
    padding: '2rem 1rem'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem'
  },
  title: {
    fontSize: '1.875rem',
    fontWeight: '700' as const,
    color: '#1f2937',
    margin: 0
  },
  addButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  successBanner: {
    backgroundColor: '#d1fae5',
    color: '#065f46',
    padding: '0.75rem 1rem',
    borderRadius: '6px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  errorBanner: {
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    padding: '0.75rem 1rem',
    borderRadius: '6px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  weekNavigation: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem',
    padding: '1rem',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  navButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#2563eb',
    backgroundColor: 'white',
    border: '1px solid #2563eb',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'all 0.15s'
  },
  weekLabel: {
    fontSize: '1.125rem',
    fontWeight: '600' as const,
    color: '#1f2937'
  },
  loadingContainer: {
    backgroundColor: 'white',
    padding: '3rem',
    borderRadius: '8px',
    textAlign: 'center' as const
  },
  loadingText: {
    fontSize: '1rem',
    color: '#6b7280'
  }
}

export default ShiftManagementPage