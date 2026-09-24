import { useEffect, useRef } from 'react'

interface StaffDeactivateModalProps {
  staffId: number
  onConfirm: (staffId: number) => Promise<void>
  onCancel: () => void
  isLoading: boolean
}

function StaffDeactivateModal({ staffId, onConfirm, onCancel, isLoading }: StaffDeactivateModalProps) {
  const confirmButtonRef = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    if (confirmButtonRef.current) {
      confirmButtonRef.current.focus()
    }
  }, [])

  const handleConfirm = async () => {
    try {
      await onConfirm(staffId)
    } catch (err) {
      console.error('Failed to deactivate staff member:', err)
    }
  }

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Escape') {
      onCancel()
    }
  }

  return (
    <div style={styles.overlay} role="dialog" aria-modal="true" aria-labelledby="deactivate-modal-title">
      <div style={styles.modal} onKeyDown={handleKeyDown}>
        <div style={styles.header}>
          <h2 id="deactivate-modal-title" style={styles.title}>Deactivate Staff Member</h2>
          <button
            onClick={onCancel}
            style={styles.closeButton}
            aria-label="Close deactivate modal"
            disabled={isLoading}
          >
            ×
          </button>
        </div>

        <div style={styles.content}>
          <div style={styles.warningIcon} aria-hidden="true">⚠️</div>
          <p style={styles.message}>
            Are you sure you want to deactivate this staff member?
          </p>
          <div style={styles.infoBox}>
            <p style={styles.infoText}>
              <strong>What happens when you deactivate:</strong>
            </p>
            <ul style={styles.infoList}>
              <li>The staff member will be removed from future scheduling</li>
              <li>All historical roster data will be retained for compliance</li>
              <li>Past shift assignments and audit records remain intact</li>
              <li>This action can be reversed by updating the staff member's status</li>
            </ul>
          </div>
        </div>

        <div style={styles.buttonGroup}>
          <button
            onClick={onCancel}
            style={styles.cancelButton}
            disabled={isLoading}
          >
            Cancel
          </button>
          <button
            ref={confirmButtonRef}
            onClick={handleConfirm}
            style={styles.confirmButton}
            disabled={isLoading}
          >
            {isLoading ? 'Deactivating...' : 'Confirm Deactivate'}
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
    zIndex: 1000,
    padding: '1rem'
  },
  modal: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
    width: '100%',
    maxWidth: '500px',
    maxHeight: '90vh',
    overflowY: 'auto' as const
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '1.5rem',
    borderBottom: '1px solid #e5e7eb'
  },
  title: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#1f2937',
    margin: 0
  },
  closeButton: {
    fontSize: '1.5rem',
    color: '#6b7280',
    backgroundColor: 'transparent',
    border: 'none',
    cursor: 'pointer',
    padding: '0',
    width: '2rem',
    height: '2rem',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: '4px',
    transition: 'background-color 0.15s'
  },
  content: {
    padding: '1.5rem'
  },
  warningIcon: {
    fontSize: '3rem',
    textAlign: 'center' as const,
    marginBottom: '1rem'
  },
  message: {
    fontSize: '1rem',
    color: '#374151',
    textAlign: 'center' as const,
    marginBottom: '1.5rem',
    fontWeight: '500'
  },
  infoBox: {
    backgroundColor: '#fef3c7',
    border: '1px solid #fbbf24',
    borderRadius: '6px',
    padding: '1rem'
  },
  infoText: {
    fontSize: '0.875rem',
    color: '#92400e',
    marginTop: 0,
    marginBottom: '0.5rem'
  },
  infoList: {
    fontSize: '0.875rem',
    color: '#92400e',
    marginTop: '0.5rem',
    marginBottom: 0,
    paddingLeft: '1.5rem'
  },
  buttonGroup: {
    display: 'flex',
    gap: '0.75rem',
    justifyContent: 'flex-end',
    padding: '1.5rem',
    borderTop: '1px solid #e5e7eb'
  },
  cancelButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  confirmButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#dc2626',
    border: 'none',
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  }
}

export default StaffDeactivateModal