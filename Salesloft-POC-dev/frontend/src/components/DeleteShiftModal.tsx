import type { ShiftAssignment } from '../types/shift.types'

interface DeleteShiftModalProps {
  shift: ShiftAssignment
  onConfirm: (shiftId: string) => Promise<void>
  onCancel: () => void
  isLoading: boolean
}

function DeleteShiftModal({ shift, onConfirm, onCancel, isLoading }: DeleteShiftModalProps) {
  const formatDateTime = (isoString: string): string => {
    const date = new Date(isoString)
    return date.toLocaleString('en-US', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  const handleConfirm = async () => {
    await onConfirm(shift.id)
  }

  return (
    <div style={styles.overlay} role="dialog" aria-modal="true" aria-labelledby="delete-modal-title">
      <div style={styles.modal}>
        <h2 id="delete-modal-title" style={styles.title}>Delete Shift Assignment</h2>
        
        <div style={styles.content}>
          <p style={styles.warningText}>
            Are you sure you want to delete this shift assignment? This action cannot be undone.
          </p>
          
          <div style={styles.shiftDetails}>
            <div style={styles.detailRow}>
              <span style={styles.detailLabel}>Staff Member:</span>
              <span style={styles.detailValue}>{shift.staffName}</span>
            </div>
            <div style={styles.detailRow}>
              <span style={styles.detailLabel}>Start Time:</span>
              <span style={styles.detailValue}>{formatDateTime(shift.startTime)}</span>
            </div>
            <div style={styles.detailRow}>
              <span style={styles.detailLabel}>End Time:</span>
              <span style={styles.detailValue}>{formatDateTime(shift.endTime)}</span>
            </div>
          </div>
        </div>

        <div style={styles.buttonGroup}>
          <button
            onClick={onCancel}
            style={styles.cancelButton}
            disabled={isLoading}
            aria-label="Cancel deletion"
          >
            Cancel
          </button>
          <button
            onClick={handleConfirm}
            style={styles.deleteButton}
            disabled={isLoading}
            aria-label="Confirm deletion"
          >
            {isLoading ? 'Deleting...' : 'Delete Shift'}
          </button>
        </div>
      </div>
    </div>
  )
}

const styles = {
  overlay: {
    position: 'fixed' as const,
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000
  },
  modal: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 4px 6px rgba(0,0,0,0.1)',
    maxWidth: '500px',
    width: '90%',
    padding: '2rem'
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: '700' as const,
    color: '#1f2937',
    marginBottom: '1rem'
  },
  content: {
    marginBottom: '1.5rem'
  },
  warningText: {
    fontSize: '0.875rem',
    color: '#dc2626',
    marginBottom: '1rem',
    fontWeight: '500' as const
  },
  shiftDetails: {
    backgroundColor: '#f9fafb',
    padding: '1rem',
    borderRadius: '6px',
    border: '1px solid #e5e7eb'
  },
  detailRow: {
    display: 'flex',
    justifyContent: 'space-between',
    marginBottom: '0.5rem'
  },
  detailLabel: {
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#6b7280'
  },
  detailValue: {
    fontSize: '0.875rem',
    color: '#374151'
  },
  buttonGroup: {
    display: 'flex',
    gap: '0.75rem',
    justifyContent: 'flex-end'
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
  deleteButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: 'white',
    backgroundColor: '#dc2626',
    border: 'none',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  }
}

export default DeleteShiftModal