import { useState } from 'react'
import { exportRosterToCsv } from '../api/rosterExportApi'
import type { ExportError } from '../api/rosterExportApi'

interface RosterExportButtonProps {
  rosterId: number
  rosterStatus: string
  disabled?: boolean
}

export default function RosterExportButton({
  rosterId,
  rosterStatus,
  disabled = false
}: RosterExportButtonProps) {
  const [isExporting, setIsExporting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const isFinalized = rosterStatus === 'FINALIZED' || rosterStatus === 'PUBLISHED'
  const isDisabled = disabled || !isFinalized || isExporting

  const handleExport = async () => {
    if (isDisabled) return

    setIsExporting(true)
    setError(null)

    try {
      await exportRosterToCsv(rosterId)
    } catch (err: any) {
      const exportError = err as ExportError
      setError(exportError.message || 'Failed to export roster')
    } finally {
      setIsExporting(false)
    }
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLButtonElement>) => {
    if (e.key === 'Enter' || e.key === ' ') {
      e.preventDefault()
      handleExport()
    }
  }

  return (
    <div style={styles.container}>
      <button
        onClick={handleExport}
        onKeyDown={handleKeyDown}
        disabled={isDisabled}
        style={{
          ...styles.button,
          ...(isDisabled ? styles.buttonDisabled : {})
        }}
        aria-label="Export roster to CSV"
        aria-busy={isExporting}
        title={!isFinalized ? 'Roster must be finalized or published to export' : undefined}
      >
        {isExporting ? (
          <>
            <span style={styles.spinner} aria-hidden="true">⟳</span>
            Exporting...
          </>
        ) : (
          <>
            <span aria-hidden="true">📥</span>
            Export to CSV
          </>
        )}
      </button>

      {error && (
        <div style={styles.errorAlert} role="alert" aria-live="assertive">
          <span style={styles.errorIcon} aria-hidden="true">⚠️</span>
          <span>{error}</span>
          <button
            onClick={() => setError(null)}
            style={styles.closeButton}
            aria-label="Dismiss error"
          >
            ✕
          </button>
        </div>
      )}
    </div>
  )
}

const styles = {
  container: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.75rem'
  },
  button: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: 500,
    borderRadius: '6px',
    border: 'none',
    backgroundColor: '#3b82f6',
    color: 'white',
    cursor: 'pointer',
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    transition: 'all 0.2s'
  },
  buttonDisabled: {
    opacity: 0.5,
    cursor: 'not-allowed'
  },
  spinner: {
    display: 'inline-block',
    animation: 'spin 1s linear infinite'
  },
  errorAlert: {
    backgroundColor: '#fef2f2',
    border: '1px solid #fca5a5',
    borderRadius: '6px',
    padding: '0.75rem 1rem',
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    color: '#991b1b',
    fontSize: '0.875rem',
    position: 'relative' as const
  },
  errorIcon: {
    fontSize: '1rem',
    flexShrink: 0
  },
  closeButton: {
    marginLeft: 'auto',
    background: 'none',
    border: 'none',
    color: '#991b1b',
    cursor: 'pointer',
    fontSize: '1rem',
    padding: '0.25rem',
    lineHeight: 1,
    flexShrink: 0
  }
}