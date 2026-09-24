import type { AssignmentResponse } from '../types/roster.types'
import type { AssignmentDTO } from '../types/rosterGeneration.types'

interface RosterGridProps {
  assignments: AssignmentResponse[]
  generatedAssignments?: AssignmentDTO[]
}

const DAYS_OF_WEEK = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']

/** "09:00:00" and "09:00" both refer to the same shift start. */
function normalizeTime(time: string | undefined): string {
  return (time ?? '').slice(0, 5)
}

function dayOfWeekFromDate(date: string | undefined): string {
  if (!date) return ''
  const parsed = new Date(`${date}T00:00:00`)
  return Number.isNaN(parsed.getTime()) ? '' : DAYS_OF_WEEK[(parsed.getDay() + 6) % 7]
}

export default function RosterGrid({ assignments, generatedAssignments }: RosterGridProps) {
  const groupedByStaff = assignments.reduce((acc, assignment) => {
    if (!acc[assignment.staffId]) {
      acc[assignment.staffId] = {}
    }
    if (!acc[assignment.staffId][assignment.dayOfWeek]) {
      acc[assignment.staffId][assignment.dayOfWeek] = []
    }
    acc[assignment.staffId][assignment.dayOfWeek].push(assignment)
    return acc
  }, {} as Record<string, Record<string, AssignmentResponse[]>>)

  const staffIds = Object.keys(groupedByStaff)

  // The generation response reports assignments by their content, not by a persisted id
  // (they're matched back to saved rows here), so compare on staff + day + start time.
  const aiGeneratedKeys = new Set(
    (generatedAssignments ?? []).map(ga =>
      `${ga.staffId}|${dayOfWeekFromDate(ga.date)}|${normalizeTime(ga.startTime)}`
    )
  )

  const isAiGenerated = (assignment: AssignmentResponse): boolean =>
    aiGeneratedKeys.has(
      `${assignment.staffId}|${assignment.dayOfWeek?.toUpperCase()}|${normalizeTime(assignment.startTime)}`
    )

  if (staffIds.length === 0) {
    return (
      <div style={styles.emptyState} role="status">
        <p>No assignments for this week. Add assignments to get started.</p>
      </div>
    )
  }

  return (
    <div style={styles.container}>
      <div style={styles.gridWrapper}>
        <table style={styles.table} role="table" aria-label="Weekly roster grid">
          <thead>
            <tr>
              <th style={styles.headerCell} scope="col">Staff ID</th>
              {DAYS_OF_WEEK.map(day => (
                <th key={day} style={styles.headerCell} scope="col">
                  {day.charAt(0) + day.slice(1).toLowerCase()}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {staffIds.map(staffId => (
              <tr key={staffId}>
                <td style={styles.staffCell}>{staffId}</td>
                {DAYS_OF_WEEK.map(day => {
                  const dayAssignments = groupedByStaff[staffId][day] || []
                  return (
                    <td key={day} style={styles.assignmentCell}>
                      {dayAssignments.length > 0 ? (
                        <div style={styles.assignmentsGroup}>
                          {dayAssignments.map((assignment, idx) => {
                            const aiGenerated = isAiGenerated(assignment)
                            return (
                              <div key={idx} style={styles.assignmentContent}>
                                <div style={styles.timeRange}>
                                  {assignment.startTime} - {assignment.endTime}
                                </div>
                                <div style={styles.shiftTemplate}>
                                  Template: {assignment.shiftTemplateId}
                                </div>
                                {aiGenerated && (
                                  <div style={styles.aiBadge} title="AI-generated assignment">
                                    <span aria-label="AI-generated" role="img">✨</span>
                                    <span style={styles.aiBadgeText}>AI</span>
                                  </div>
                                )}
                              </div>
                            )
                          })}
                        </div>
                      ) : (
                        <span style={styles.emptyCell}>—</span>
                      )}
                    </td>
                  )
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

const styles = {
  container: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    overflow: 'hidden'
  },
  gridWrapper: {
    overflowX: 'auto' as const
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const,
    minWidth: '800px'
  },
  headerCell: {
    padding: '1rem',
    textAlign: 'left' as const,
    fontSize: '0.875rem',
    fontWeight: 600,
    color: '#374151',
    backgroundColor: '#f9fafb',
    borderBottom: '2px solid #e5e7eb'
  },
  staffCell: {
    padding: '1rem',
    fontSize: '0.875rem',
    fontWeight: 500,
    color: '#111827',
    borderBottom: '1px solid #e5e7eb',
    backgroundColor: '#f9fafb'
  },
  assignmentCell: {
    padding: '1rem',
    fontSize: '0.875rem',
    color: '#6b7280',
    borderBottom: '1px solid #e5e7eb',
    verticalAlign: 'top' as const
  },
  assignmentContent: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem',
    position: 'relative' as const
  },
  timeRange: {
    fontSize: '0.875rem',
    fontWeight: 500,
    color: '#111827'
  },
  shiftTemplate: {
    fontSize: '0.75rem',
    color: '#6b7280'
  },
  aiBadge: {
    display: 'inline-flex',
    alignItems: 'center',
    gap: '0.25rem',
    marginTop: '0.25rem',
    padding: '0.125rem 0.375rem',
    backgroundColor: '#eff6ff',
    border: '1px solid #bfdbfe',
    borderRadius: '4px',
    fontSize: '0.625rem',
    fontWeight: 600,
    color: '#1e40af',
    width: 'fit-content'
  },
  aiBadgeText: {
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  emptyCell: {
    color: '#d1d5db'
  },
  emptyState: {
    padding: '3rem',
    textAlign: 'center' as const,
    color: '#6b7280',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  assignmentsGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem'
  }
}