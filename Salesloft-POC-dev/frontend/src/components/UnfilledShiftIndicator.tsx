import type { UnfilledShiftDTO } from '../types/rosterGeneration.types'

interface UnfilledShiftIndicatorProps {
  unfilledShifts: UnfilledShiftDTO[]
}

export default function UnfilledShiftIndicator({ unfilledShifts = [] }: UnfilledShiftIndicatorProps) {
  if (!unfilledShifts || unfilledShifts.length === 0) {
    return null
  }

  return (
    <div style={styles.panel} role="region" aria-labelledby="unfilled-shifts-heading">
      <h3 id="unfilled-shifts-heading" style={styles.heading}>
        Unfilled Shifts
      </h3>
      
      <p style={styles.description}>
        The following shifts could not be filled during AI generation:
      </p>

      <div style={styles.shiftList}>
        {unfilledShifts.map((shift) => (
          <div key={shift.shiftId} style={styles.shiftCard}>
            <div style={styles.shiftHeader}>
              <span style={styles.icon} aria-hidden="true">📅</span>
              <span style={styles.shiftTitle}>Shift ID: {shift.shiftId}</span>
            </div>
            
            <div style={styles.shiftDetails}>
              <div style={styles.detailRow}>
                <span style={styles.detailLabel}>Date:</span>
                <span style={styles.detailValue}>{shift.date}</span>
              </div>

              <div style={styles.reasonSection}>
                <span style={styles.reasonLabel}>Reason:</span>
                <span style={styles.reasonText}>{shift.reason}</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

const styles = {
  panel: {
    backgroundColor: '#fef2f2',
    border: '1px solid #fca5a5',
    borderRadius: '8px',
    padding: '1.5rem',
    marginBottom: '1.5rem'
  },
  heading: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: '#991b1b',
    marginBottom: '0.5rem'
  },
  description: {
    fontSize: '0.875rem',
    color: '#6b7280',
    marginBottom: '1rem'
  },
  shiftList: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem'
  },
  shiftCard: {
    backgroundColor: 'white',
    border: '1px solid #fca5a5',
    borderRadius: '6px',
    padding: '1rem'
  },
  shiftHeader: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    marginBottom: '0.75rem'
  },
  icon: {
    fontSize: '1.25rem'
  },
  shiftTitle: {
    fontSize: '0.875rem',
    fontWeight: 600,
    color: '#111827'
  },
  shiftDetails: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem'
  },
  detailRow: {
    display: 'flex',
    gap: '0.5rem',
    fontSize: '0.875rem'
  },
  detailLabel: {
    fontWeight: 500,
    color: '#6b7280',
    minWidth: '4rem'
  },
  detailValue: {
    color: '#111827'
  },
  reasonSection: {
    marginTop: '0.5rem',
    padding: '0.75rem',
    backgroundColor: '#fef2f2',
    borderRadius: '4px',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem'
  },
  reasonLabel: {
    fontSize: '0.75rem',
    fontWeight: 600,
    color: '#991b1b',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  reasonText: {
    fontSize: '0.875rem',
    color: '#374151',
    lineHeight: '1.5'
  }
}