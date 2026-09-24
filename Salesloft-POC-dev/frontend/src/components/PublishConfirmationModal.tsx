import { useEffect, useRef } from 'react'

interface PublishConfirmationModalProps {
  isOpen: boolean
  onConfirm: () => void
  onCancel: () => void
  hasViolations: boolean
  violations?: string[]
}

export default function PublishConfirmationModal({
  isOpen,
  onConfirm,
  onCancel,
  hasViolations,
  violations = []
}: PublishConfirmationModalProps) {
  const modalRef = useRef<HTMLDivElement>(null)
  const confirmButtonRef = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    if (isOpen && confirmButtonRef.current) {
      confirmButtonRef.current.focus()
    }
  }, [isOpen])

  useEffect(() => {
    if (!isOpen) return

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onCancel()
      } else if (e.key === 'Enter' && !hasViolations) {
        onConfirm()
      }
    }

    const handleClickOutside = (e: MouseEvent) => {
      if (modalRef.current && !modalRef.current.contains(e.target as Node)) {
        onCancel()
      }
    }

    document.addEventListener('keydown', handleKeyDown)
    document.addEventListener('mousedown', handleClickOutside)

    return () => {
      document.removeEventListener('keydown', handleKeyDown)
      document.removeEventListener('mousedown', handleClickOutside)
    }
  }, [isOpen, onCancel, onConfirm, hasViolations])

  if (!isOpen) return null

  return (
    <div style={styles.overlay} role="dialog" aria-modal="true" aria-labelledby="modal-title">
      <div ref={modalRef} style={styles.modal}>
        <h2 id="modal-title" style={styles.title}>
          {hasViolations ? 'Cannot Publish Roster' : 'Confirm Publish'}
        </h2>

        {hasViolations ? (
          <div>
            <p style={styles.description}>
              This roster cannot be published due to the following violations:
            </p>
            <ul style={styles.violationList}>
              {violations.map((violation, index) => (
                <li key={`${index}-${violation}`} style={styles.violationItem}>
                  {violation}
                </li>
              ))}
            </ul>
            <p style={styles.description}>
              Please resolve these issues before publishing.
            </p>
          </div>
        ) : (
          <div>
            <p style={styles.description}>
              Publishing this roster will make it visible to all staff members. 
              Once published, the roster cannot be unpublished.
            </p>
            <p style={styles.description}>
              Are you sure you want to continue?
            </p>
          </div>
        )}

        <div style={styles.buttonContainer}>
          {hasViolations ? (
            <button
              ref={confirmButtonRef}
              onClick={onCancel}
              style={styles.primaryButton}
              aria-label="Close dialog"
            >
              Close
            </button>
          ) : (
            <>
              <button
                onClick={onCancel}
                style={styles.secondaryButton}
                aria-label="Cancel publish"
              >
                Cancel
              </button>
              <button
                ref={confirmButtonRef}
                onClick={onConfirm}
                style={styles.primaryButton}
                aria-label="Confirm publish"
              >
                Publish Roster
              </button>
            </>
          )}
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
    padding: '2rem',
    maxWidth: '500px',
    width: '90%',
    boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)'
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: 600,
    marginBottom: '1rem',
    color: '#111827'
  },
  description: {
    fontSize: '1rem',
    color: '#6b7280',
    marginBottom: '1rem',
    lineHeight: 1.5
  },
  violationList: {
    listStyle: 'disc',
    paddingLeft: '1.5rem',
    marginBottom: '1rem'
  },
  violationItem: {
    fontSize: '0.875rem',
    color: '#991b1b',
    marginBottom: '0.5rem'
  },
  buttonContainer: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '1rem',
    marginTop: '1.5rem'
  },
  primaryButton: {
    padding: '0.5rem 1.5rem',
    backgroundColor: '#2563eb',
    color: 'white',
    border: 'none',
    borderRadius: '6px',
    fontSize: '1rem',
    fontWeight: 500,
    cursor: 'pointer'
  },
  secondaryButton: {
    padding: '0.5rem 1.5rem',
    backgroundColor: 'white',
    color: '#374151',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    fontSize: '1rem',
    fontWeight: 500,
    cursor: 'pointer'
  }
}