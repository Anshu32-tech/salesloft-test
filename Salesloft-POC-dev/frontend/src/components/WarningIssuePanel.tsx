import type { HolidayWarningDTO } from '../types/rosterGeneration.types'

interface WarningIssuePanelProps {
  /** Free-text warnings the agent could not resolve during generation. */
  unresolvedWarnings?: string[]
  /** Holiday-specific warnings, which carry a date and coverage flag. */
  holidayWarnings?: HolidayWarningDTO[]
}

export default function WarningIssuePanel({
  unresolvedWarnings = [],
  holidayWarnings = []
}: WarningIssuePanelProps) {
  if (unresolvedWarnings.length === 0 && holidayWarnings.length === 0) {
    return null
  }

  return (
    <div style={styles.panel} role="region" aria-labelledby="warnings-heading">
      <h3 id="warnings-heading" style={styles.heading}>
        Warnings & Issues
      </h3>

      <ul style={styles.warningList} aria-label="List of warnings and issues">
        {holidayWarnings.map((warning, index) => (
          <li
            key={`holiday-${warning.date}-${index}`}
            style={{
              ...styles.warningItem,
              ...(warning.insufficientCoverage ? styles.errorItem : styles.warningItemDefault)
            }}
          >
            <div style={styles.warningHeader}>
              <span
                style={styles.severityBadge}
                aria-label={warning.insufficientCoverage ? 'Severity: error' : 'Severity: warning'}
              >
                <span style={styles.icon} aria-hidden="true">
                  {warning.insufficientCoverage ? '⚠️' : 'ℹ️'}
                </span>
                <span style={styles.severityText}>
                  {warning.insufficientCoverage ? 'Error' : 'Warning'}
                </span>
              </span>
            </div>

            <p style={styles.warningMessage}>{warning.message}</p>

            <div style={styles.affectedEntities}>
              <span style={styles.entityTag}>Date: {warning.date}</span>
              {warning.holidayName && (
                <span style={styles.entityTag}>Holiday: {warning.holidayName}</span>
              )}
            </div>
          </li>
        ))}

        {unresolvedWarnings.map((message, index) => (
          <li
            key={`unresolved-${index}`}
            style={{ ...styles.warningItem, ...styles.warningItemDefault }}
          >
            <div style={styles.warningHeader}>
              <span style={styles.severityBadge} aria-label="Severity: warning">
                <span style={styles.icon} aria-hidden="true">ℹ️</span>
                <span style={styles.severityText}>Warning</span>
              </span>
            </div>

            <p style={styles.warningMessage}>{message}</p>
          </li>
        ))}
      </ul>
    </div>
  )
}

const styles = {
  panel: {
    backgroundColor: '#fef3c7',
    border: '1px solid #fbbf24',
    borderRadius: '8px',
    padding: '1.5rem',
    marginBottom: '1.5rem'
  },
  heading: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: '#92400e',
    marginBottom: '1rem'
  },
  warningList: {
    listStyle: 'none',
    padding: 0,
    margin: 0,
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem'
  },
  warningItem: {
    padding: '1rem',
    borderRadius: '6px',
    backgroundColor: 'white'
  },
  warningItemDefault: {
    border: '1px solid #fbbf24'
  },
  errorItem: {
    border: '1px solid #ef4444'
  },
  warningHeader: {
    marginBottom: '0.5rem'
  },
  severityBadge: {
    display: 'inline-flex',
    alignItems: 'center',
    gap: '0.375rem',
    padding: '0.25rem 0.625rem',
    borderRadius: '4px',
    backgroundColor: '#fef3c7',
    fontSize: '0.75rem',
    fontWeight: 600
  },
  icon: {
    fontSize: '1rem'
  },
  severityText: {
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  warningMessage: {
    fontSize: '0.875rem',
    color: '#374151',
    lineHeight: '1.5',
    margin: 0
  },
  affectedEntities: {
    display: 'flex',
    gap: '0.5rem',
    marginTop: '0.75rem'
  },
  entityTag: {
    fontSize: '0.75rem',
    padding: '0.25rem 0.5rem',
    backgroundColor: '#f3f4f6',
    color: '#6b7280',
    borderRadius: '4px',
    fontWeight: 500
  }
}