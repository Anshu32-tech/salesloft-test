interface PublishBlockedBannerProps {
  violationCount: number
  errorCount: number
  warningCount: number
}

export default function PublishBlockedBanner({
  violationCount,
  errorCount,
  warningCount
}: PublishBlockedBannerProps) {
  return (
    <div 
      style={styles.banner} 
      role="alert" 
      aria-live="assertive"
      aria-atomic="true"
    >
      <div style={styles.iconContainer}>
        <span style={styles.icon} aria-hidden="true">🚫</span>
      </div>
      <div style={styles.content}>
        <h3 style={styles.title}>
          Publication Blocked
        </h3>
        <p style={styles.message}>
          This roster cannot be published until all compliance issues are corrected.
        </p>
        <div style={styles.summary}>
          <span style={styles.summaryItem}>
            <span style={styles.errorBadge} aria-label={`${errorCount} errors`}>
              {errorCount} Error{errorCount !== 1 ? 's' : ''}
            </span>
          </span>
          {warningCount > 0 && (
            <span style={styles.summaryItem}>
              <span style={styles.warningBadge} aria-label={`${warningCount} warnings`}>
                {warningCount} Warning{warningCount !== 1 ? 's' : ''}
              </span>
            </span>
          )}
          <span style={styles.summaryText}>
            Total: {violationCount} issue{violationCount !== 1 ? 's' : ''}
          </span>
        </div>
      </div>
    </div>
  )
}

const styles = {
  banner: {
    backgroundColor: '#fef2f2',
    border: '2px solid #dc2626',
    borderRadius: '8px',
    padding: '1.25rem',
    marginBottom: '1.5rem',
    display: 'flex',
    gap: '1rem',
    alignItems: 'flex-start'
  },
  iconContainer: {
    flexShrink: 0
  },
  icon: {
    fontSize: '2rem',
    lineHeight: 1
  },
  content: {
    flex: 1
  },
  title: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: '#991b1b',
    marginBottom: '0.5rem'
  },
  message: {
    fontSize: '0.875rem',
    color: '#7f1d1d',
    marginBottom: '0.75rem',
    lineHeight: 1.5
  },
  summary: {
    display: 'flex',
    gap: '0.75rem',
    alignItems: 'center',
    flexWrap: 'wrap' as const
  },
  summaryItem: {
    display: 'inline-flex'
  },
  errorBadge: {
    display: 'inline-block',
    padding: '0.25rem 0.625rem',
    backgroundColor: '#dc2626',
    color: 'white',
    fontSize: '0.75rem',
    fontWeight: 600,
    borderRadius: '4px',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  warningBadge: {
    display: 'inline-block',
    padding: '0.25rem 0.625rem',
    backgroundColor: '#f59e0b',
    color: 'white',
    fontSize: '0.75rem',
    fontWeight: 600,
    borderRadius: '4px',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  summaryText: {
    fontSize: '0.875rem',
    color: '#7f1d1d',
    fontWeight: 500
  }
}