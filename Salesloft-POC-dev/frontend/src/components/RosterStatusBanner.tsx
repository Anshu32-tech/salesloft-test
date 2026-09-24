import { useEffect, useRef } from 'react'

interface RosterStatusBannerProps {
  status: string
  version: number
  hasUnsavedChanges: boolean
  errorMessage?: string | null
  warningMessage?: string | null
  onDismissWarning?: () => void
}

export default function RosterStatusBanner({
  status,
  version,
  hasUnsavedChanges,
  errorMessage,
  warningMessage,
  onDismissWarning
}: RosterStatusBannerProps) {
  const announcementRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (announcementRef.current && (errorMessage || warningMessage)) {
      announcementRef.current.focus()
    }
  }, [errorMessage, warningMessage])

  return (
    <div style={styles.container}>
      <div style={styles.statusRow}>
        <div style={styles.statusItem}>
          <span style={styles.label}>Status:</span>
          <span style={{
            ...styles.statusBadge,
            backgroundColor: status === 'published' ? '#10b981' : '#f59e0b'
          }}>
            {status === 'published' ? 'Published' : 'Draft'}
          </span>
        </div>
        <div style={styles.statusItem}>
          <span style={styles.label}>Version:</span>
          <span style={styles.value}>{version}</span>
        </div>
        {hasUnsavedChanges && (
          <div style={styles.statusItem}>
            <span style={styles.unsavedIndicator}>● Unsaved changes</span>
          </div>
        )}
      </div>

      {errorMessage && (
        <div
          ref={announcementRef}
          role="alert"
          aria-live="assertive"
          style={styles.errorBanner}
          tabIndex={-1}
        >
          <strong>Error:</strong> {errorMessage}
        </div>
      )}

      {warningMessage && !errorMessage && (
        <div
          ref={announcementRef}
          role="alert"
          aria-live="polite"
          style={styles.warningBanner}
          tabIndex={-1}
        >
          <div style={styles.warningContent}>
            <span><strong>Warning:</strong> {warningMessage}</span>
            {onDismissWarning && (
              <button
                onClick={onDismissWarning}
                style={styles.dismissButton}
                aria-label="Dismiss warning"
              >
                ×
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  )
}

const styles = {
  container: {
    marginBottom: '1.5rem'
  },
  statusRow: {
    display: 'flex',
    alignItems: 'center',
    gap: '2rem',
    padding: '1rem',
    backgroundColor: '#f9fafb',
    borderRadius: '8px',
    border: '1px solid #e5e7eb'
  },
  statusItem: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem'
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: 600,
    color: '#6b7280'
  },
  value: {
    fontSize: '0.875rem',
    color: '#111827'
  },
  statusBadge: {
    padding: '0.25rem 0.75rem',
    borderRadius: '9999px',
    fontSize: '0.75rem',
    fontWeight: 600,
    color: 'white'
  },
  unsavedIndicator: {
    fontSize: '0.875rem',
    color: '#f59e0b',
    fontWeight: 500
  },
  errorBanner: {
    marginTop: '1rem',
    padding: '1rem',
    backgroundColor: '#fef2f2',
    border: '1px solid #fecaca',
    borderRadius: '8px',
    color: '#991b1b',
    outline: 'none'
  },
  warningBanner: {
    marginTop: '1rem',
    padding: '1rem',
    backgroundColor: '#fffbeb',
    border: '1px solid #fde68a',
    borderRadius: '8px',
    color: '#92400e',
    outline: 'none'
  },
  warningContent: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center'
  },
  dismissButton: {
    background: 'none',
    border: 'none',
    fontSize: '1.5rem',
    color: '#92400e',
    cursor: 'pointer',
    padding: '0 0.5rem',
    lineHeight: 1
  }
}