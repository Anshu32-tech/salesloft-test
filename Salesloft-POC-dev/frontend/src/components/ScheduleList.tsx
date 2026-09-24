import type { ShiftDetail } from '../types/schedule.types'

interface ScheduleListProps {
  shifts: ShiftDetail[]
  onRequestChange?: (shift: ShiftDetail) => void
}

function ScheduleList({ shifts, onRequestChange }: ScheduleListProps) {
  const formatDate = (dateString: string) => {
    const parts = dateString.split('-')
    if (parts.length === 3) {
      const year = parseInt(parts[0], 10)
      const month = parseInt(parts[1], 10) - 1
      const day = parseInt(parts[2], 10)
      const date = new Date(year, month, day)
      return date.toLocaleDateString('en-US', { 
        weekday: 'long', 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric' 
      })
    }
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', { 
      weekday: 'long', 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric' 
    })
  }

  const formatTime = (dateTimeString: string) => {
    const date = new Date(dateTimeString)
    return date.toLocaleTimeString('en-US', { 
      hour: '2-digit', 
      minute: '2-digit',
      hour12: true
    })
  }

  const groupShiftsByDate = (shifts: ShiftDetail[]) => {
    const grouped: { [key: string]: ShiftDetail[] } = {}
    shifts.forEach(shift => {
      if (!grouped[shift.date]) {
        grouped[shift.date] = []
      }
      grouped[shift.date].push(shift)
    })
    return grouped
  }

  const groupedShifts = groupShiftsByDate(shifts)
  const sortedDates = Object.keys(groupedShifts).sort()

  return (
    <div style={styles.container}>
      <h2 style={styles.heading}>Upcoming Shifts ({shifts.length})</h2>
      <div style={styles.listContainer} role="list" aria-label="Upcoming shifts">
        {sortedDates.map(date => (
          <div key={date} style={styles.dateGroup}>
            <h3 style={styles.dateHeader}>{formatDate(date)}</h3>
            {groupedShifts[date].map(shift => (
              <article 
                key={shift.shiftId} 
                style={styles.shiftCard}
                role="listitem"
                aria-label={`Shift on ${formatDate(shift.date)} from ${formatTime(shift.startTime)} to ${formatTime(shift.endTime)}`}
              >
                <div style={styles.shiftHeader}>
                  <div style={styles.timeContainer}>
                    <span style={styles.timeLabel}>Time:</span>
                    <span style={styles.timeValue}>
                      {formatTime(shift.startTime)} - {formatTime(shift.endTime)}
                    </span>
                  </div>
                  <div style={styles.roleBadge}>
                    {shift.role}
                  </div>
                </div>
                <div style={styles.shiftDetails}>
                  <div style={styles.detailRow}>
                    <span style={styles.detailLabel}>Location:</span>
                    <span style={styles.detailValue}>{shift.location}</span>
                  </div>
                  <div style={styles.detailRow}>
                    <span style={styles.detailLabel}>Shift ID:</span>
                    <span style={styles.detailValue}>{shift.shiftId}</span>
                  </div>
                  <div style={styles.detailRow}>
                    <span style={styles.detailLabel}>Published:</span>
                    <span style={styles.detailValue}>
                      {new Date(shift.publishedAt).toLocaleDateString()}
                    </span>
                  </div>
                  {onRequestChange && (
                    <div style={styles.actionContainer}>
                      <button
                        onClick={() => onRequestChange(shift)}
                        style={styles.actionButton}
                        aria-label={`Request change for shift ${shift.shiftId}`}
                      >
                        Request Change
                      </button>
                    </div>
                  )}
                </div>
              </article>
            ))}
          </div>
        ))}
      </div>
    </div>
  )
}

const styles = {
  container: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    padding: '1.5rem'
  },
  heading: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#1f2937',
    marginBottom: '1.5rem'
  },
  listContainer: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '2rem'
  },
  dateGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem'
  },
  dateHeader: {
    fontSize: '1rem',
    fontWeight: '600',
    color: '#374151',
    paddingBottom: '0.5rem',
    borderBottom: '2px solid #e5e7eb'
  },
  shiftCard: {
    padding: '1rem',
    backgroundColor: '#f9fafb',
    borderRadius: '6px',
    border: '1px solid #e5e7eb',
    transition: 'box-shadow 0.15s'
  },
  shiftHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1rem',
    paddingBottom: '0.75rem',
    borderBottom: '1px solid #e5e7eb'
  },
  timeContainer: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem'
  },
  timeLabel: {
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#6b7280',
    textTransform: 'uppercase' as const
  },
  timeValue: {
    fontSize: '1rem',
    fontWeight: '600',
    color: '#1f2937'
  },
  roleBadge: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#1f2937',
    backgroundColor: '#dbeafe',
    borderRadius: '9999px'
  },
  shiftDetails: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem'
  },
  detailRow: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center'
  },
  detailLabel: {
    fontSize: '0.875rem',
    color: '#6b7280'
  },
  detailValue: {
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151'
  },
  actionContainer: {
    marginTop: '0.75rem',
    display: 'flex',
    justifyContent: 'flex-end'
  },
  actionButton: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#2563eb',
    backgroundColor: 'transparent',
    border: '1px solid #2563eb',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.15s',
    outline: 'none'
  }
}

export default ScheduleList