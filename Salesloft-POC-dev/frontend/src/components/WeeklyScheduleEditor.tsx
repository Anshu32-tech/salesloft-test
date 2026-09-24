import { memo, useMemo } from 'react'
import type { ShiftAssignment } from '../types/shift.types'
import type { StaffResponse } from '../types/staff.types'

interface WeeklyScheduleEditorProps {
  shifts: ShiftAssignment[]
  staffList?: StaffResponse[]
  weekStart: string
  weekEnd: string
  onEditShift: (shift: ShiftAssignment) => void
  onCreateShift: (date: string, staffId?: number) => void
  onDeleteShift?: (shift: ShiftAssignment) => void
}

const getLocalDateString = (d: Date): string => {
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function WeeklyScheduleEditor({ shifts, staffList, weekStart, weekEnd, onEditShift, onCreateShift }: WeeklyScheduleEditorProps) {
  const weekDays = useMemo(() => {
    if (!weekStart || !weekEnd) return []
    
    const [sYear, sMonth, sDay] = weekStart.split('-').map(Number)
    const [eYear, eMonth, eDay] = weekEnd.split('-').map(Number)
    
    const start = new Date(sYear, sMonth - 1, sDay)
    const end = new Date(eYear, eMonth - 1, eDay)
    const days: Date[] = []
    
    const current = new Date(start)
    while (current <= end) {
      days.push(new Date(current))
      current.setDate(current.getDate() + 1)
    }
    
    return days
  }, [weekStart, weekEnd])

  const staffGroups = useMemo(() => {
    const groups = new Map<number, { staffId: number; staffName: string; shifts: ShiftAssignment[] }>()
    
    if (staffList && staffList.length > 0) {
      staffList.forEach(s => {
        groups.set(s.id, {
          staffId: s.id,
          staffName: s.name,
          shifts: []
        })
      })
    }

    shifts.forEach(shift => {
      if (!groups.has(shift.staffId)) {
        groups.set(shift.staffId, {
          staffId: shift.staffId,
          staffName: shift.staffName,
          shifts: []
        })
      }
      groups.get(shift.staffId)!.shifts.push(shift)
    })
    
    return Array.from(groups.values())
  }, [shifts, staffList])

  const getShiftsForDay = (staffId: number, date: Date): ShiftAssignment[] => {
    const targetDateStr = getLocalDateString(date)
    return shifts.filter(shift => {
      // If startTime has no Z suffix, treat as local datetime string
      const isLocal = !shift.startTime.endsWith('Z')
      const shiftDateStr = isLocal
        ? shift.startTime.slice(0, 10)
        : getLocalDateString(new Date(shift.startTime))
      return shift.staffId === staffId && shiftDateStr === targetDateStr
    })
  }

  const formatTime = (isoString: string): string => {
    // If it's a local datetime string (no Z suffix), extract time directly
    if (!isoString.endsWith('Z') && isoString.includes('T')) {
      return isoString.slice(11, 16)
    }
    const date = new Date(isoString)
    return date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', hour12: false })
  }

  const formatDate = (date: Date): string => {
    return date.toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric' })
  }

  if (weekDays.length === 0) {
    return (
      <div style={styles.emptyState}>
        <p style={styles.emptyStateText}>Select a week to view the schedule</p>
      </div>
    )
  }

  return (
    <div style={styles.container}>
      <div style={styles.gridContainer}>
        <div style={styles.grid}>
          <div style={styles.headerRow}>
            <div style={styles.staffHeaderCell}>Staff Member</div>
            {weekDays.map((day) => (
              <div key={getLocalDateString(day)} style={styles.dayHeaderCell}>
                {formatDate(day)}
              </div>
            ))}
          </div>

          {staffGroups.length === 0 && (
            <div style={styles.noStaffRow}>
              <div style={styles.noStaffCell}>
                No shift assignments for this week
              </div>
            </div>
          )}

          {staffGroups.map(group => (
            <div key={group.staffId} style={styles.staffRow}>
              <div style={styles.staffNameCell}>
                {group.staffName}
              </div>
              {weekDays.map((day) => {
                const dayShifts = getShiftsForDay(group.staffId, day)
                const dateKey = getLocalDateString(day)
                return (
                  <div key={dateKey} style={styles.dayCell}>
                    {dayShifts.length === 0 ? (
                      <button
                        onClick={() => onCreateShift(dateKey, group.staffId)}
                        style={styles.addShiftButton}
                        aria-label={`Add shift for ${group.staffName} on ${formatDate(day)}`}
                      >
                        + Add
                      </button>
                    ) : (
                      dayShifts.map(shift => (
                        <button
                          key={shift.id}
                          onClick={() => onEditShift(shift)}
                          style={styles.shiftBlock}
                          aria-label={`Edit shift for ${group.staffName} from ${formatTime(shift.startTime)} to ${formatTime(shift.endTime)}`}
                        >
                          <div style={styles.shiftTime}>
                            {formatTime(shift.startTime)} - {formatTime(shift.endTime)}
                          </div>
                        </button>
                      ))
                    )}
                  </div>
                )
              })}
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}

const styles = {
  container: {
    width: '100%',
    overflowX: 'auto' as const
  },
  gridContainer: {
    minWidth: '800px'
  },
  grid: {
    display: 'flex',
    flexDirection: 'column' as const,
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    overflow: 'hidden'
  },
  headerRow: {
    display: 'grid',
    gridTemplateColumns: '200px repeat(7, 1fr)',
    borderBottom: '2px solid #e5e7eb'
  },
  staffHeaderCell: {
    padding: '1rem',
    fontSize: '0.75rem',
    fontWeight: '600' as const,
    color: '#6b7280',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em',
    backgroundColor: '#f9fafb',
    borderRight: '1px solid #e5e7eb'
  },
  dayHeaderCell: {
    padding: '1rem',
    fontSize: '0.75rem',
    fontWeight: '600' as const,
    color: '#6b7280',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em',
    textAlign: 'center' as const,
    backgroundColor: '#f9fafb',
    borderRight: '1px solid #e5e7eb'
  },
  staffRow: {
    display: 'grid',
    gridTemplateColumns: '200px repeat(7, 1fr)',
    borderBottom: '1px solid #e5e7eb'
  },
  staffNameCell: {
    padding: '1rem',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#374151',
    backgroundColor: '#f9fafb',
    borderRight: '1px solid #e5e7eb',
    display: 'flex',
    alignItems: 'center'
  },
  dayCell: {
    padding: '0.5rem',
    minHeight: '80px',
    borderRight: '1px solid #e5e7eb',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem',
    alignItems: 'stretch'
  },
  addShiftButton: {
    padding: '0.5rem',
    fontSize: '0.75rem',
    color: '#2563eb',
    backgroundColor: 'transparent',
    border: '1px dashed #2563eb',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.15s',
    textAlign: 'center' as const
  },
  shiftBlock: {
    padding: '0.5rem',
    fontSize: '0.75rem',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s',
    textAlign: 'left' as const
  },
  shiftTime: {
    fontWeight: '500' as const
  },
  emptyState: {
    backgroundColor: 'white',
    padding: '3rem',
    borderRadius: '8px',
    textAlign: 'center' as const
  },
  emptyStateText: {
    fontSize: '1rem',
    color: '#6b7280'
  },
  noStaffRow: {
    padding: '2rem',
    textAlign: 'center' as const
  },
  noStaffCell: {
    fontSize: '0.875rem',
    color: '#6b7280'
  }
}

export default memo(WeeklyScheduleEditor)