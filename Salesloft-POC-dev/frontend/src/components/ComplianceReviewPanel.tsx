import { useState, useEffect, useRef } from 'react'
import { getComplianceResults } from '../api/complianceApi'
import type { ComplianceResult } from '../types/compliance.types'

interface ComplianceReviewPanelProps {
  rosterId: number
  facilityId: number
  weekStartDate: string
  triggerRecheck?: number
  onComplianceChange?: (result: ComplianceResult | null) => void
}

export default function ComplianceReviewPanel({
  rosterId,
  facilityId,
  weekStartDate,
  triggerRecheck = 0,
  onComplianceChange
}: ComplianceReviewPanelProps) {
  const [complianceData, setComplianceData] = useState<ComplianceResult | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const panelRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    let isMounted = true

    const fetchCompliance = async () => {
      setIsLoading(true)
      setError(null)

      try {
        const result = await getComplianceResults(rosterId, facilityId, weekStartDate)
        if (isMounted) {
          setComplianceData(result)
          if (onComplianceChange) {
            onComplianceChange(result)
          }
        }
      } catch (err: any) {
        if (isMounted) {
          setError(err.message || 'Failed to check compliance')
          setComplianceData(null)
          if (onComplianceChange) {
            onComplianceChange(null)
          }
        }
      } finally {
        if (isMounted) {
          setIsLoading(false)
        }
      }
    }

    fetchCompliance()

    return () => {
      isMounted = false
    }
  }, [rosterId, facilityId, weekStartDate, triggerRecheck, onComplianceChange])

  const handleRetry = () => {
    setError(null)
    setIsLoading(true)
    getComplianceResults(rosterId, facilityId, weekStartDate)
      .then(result => {
        setComplianceData(result)
        if (onComplianceChange) {
          onComplianceChange(result)
        }
      })
      .catch(err => {
        setError(err.message || 'Failed to check compliance')
        setComplianceData(null)
        if (onComplianceChange) {
          onComplianceChange(null)
        }
      })
      .finally(() => {
        setIsLoading(false)
      })
  }

  const errorViolations = complianceData?.violations.filter(v => v.severity === 'ERROR' || v.severity === 'BLOCKING') || []

  return (
    <div ref={panelRef} style={styles.panel}>
      <div style={styles.header}>
        <h2 style={styles.title}>Compliance Review</h2>
        <button
          type="button"
          onClick={handleRetry}
          disabled={isLoading}
          style={styles.refreshButton}
          aria-label="Refresh compliance check"
        >
          {isLoading ? 'Refreshing...' : 'Refresh'}
        </button>
        {complianceData && (
          <span 
            style={{
              ...styles.statusBadge,
              ...(complianceData.overallStatus === 'PASS' ? styles.statusPass : {}),
              ...(complianceData.overallStatus === 'WARNING' ? styles.statusWarning : {}),
              ...(complianceData.overallStatus === 'NOT_EVALUATED' ? styles.statusWarning : {}),
              ...(complianceData.overallStatus === 'BLOCKED' ? styles.statusBlocked : {})
            }}
            role="status"
            aria-label={`Compliance status: ${complianceData.overallStatus}`}
          >
            {complianceData.overallStatus}
          </span>
        )}
      </div>

      <div role="status" aria-live="polite" aria-atomic="true" style={styles.srOnly}>
        {isLoading && 'Checking compliance, please wait...'}
        {complianceData && !isLoading && `Compliance check complete. Status: ${complianceData.overallStatus}. ${complianceData.violations.length} issue${complianceData.violations.length !== 1 ? 's' : ''} found.`}
        {error && !isLoading && `Compliance check failed: ${error}`}
      </div>

      {isLoading && (
        <div style={styles.loadingState}>
          <span style={styles.spinner} aria-hidden="true">⟳</span>
          <span>Checking compliance...</span>
        </div>
      )}

      {error && !isLoading && (
        <div style={styles.errorState} role="alert">
          <div style={styles.errorContent}>
            <span style={styles.errorIcon} aria-hidden="true">⚠️</span>
            <div>
              <p style={styles.errorMessage}>{error}</p>
              <button
                onClick={handleRetry}
                style={styles.retryButton}
                aria-label="Retry compliance check"
              >
                Retry
              </button>
            </div>
          </div>
        </div>
      )}

      {!isLoading && !error && complianceData && (
        <>
          {errorViolations.length === 0 ? (
            <div style={styles.successState} role="status">
              <span style={styles.successIcon} aria-hidden="true">✓</span>
              <div>
                <p style={styles.successTitle}>All Checks Passed</p>
                <p style={styles.successMessage}>
                  This roster meets all compliance requirements and is ready to publish.
                </p>
              </div>
            </div>
          ) : (
            <div style={styles.errorsBlock} role="alert">
              <div style={styles.errorsBlockHeader}>
                <span style={styles.errorsBlockIcon} aria-hidden="true">⚠️</span>
                <span style={styles.errorsBlockTitle}>
                  {errorViolations.length} compliance issue{errorViolations.length !== 1 ? 's' : ''} detected — review before publishing
                </span>
              </div>
              <ul style={styles.violationList} role="list">
                {errorViolations.map((violation, idx) => (
                  <li key={violation.violationId ?? idx} style={styles.violationItem}>
                    <span style={styles.violationCode}>{violation.ruleCode}</span>
                    <span style={styles.violationMessage}>{violation.message}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}

          {complianceData.checkedAt && (
            <p style={styles.timestamp}>
              Last checked: {new Date(complianceData.checkedAt).toLocaleString()}
            </p>
          )}
        </>
      )}
    </div>
  )
}

const styles = {
  panel: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    padding: '1.5rem',
    marginBottom: '1.5rem'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem'
  },
  title: {
    fontSize: '1.25rem',
    fontWeight: 600,
    color: '#111827'
  },
  refreshButton: {
    marginLeft: 'auto',
    marginRight: '0.75rem',
    padding: '0.375rem 0.75rem',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    backgroundColor: 'white',
    color: '#374151',
    fontSize: '0.75rem',
    fontWeight: 600,
    cursor: 'pointer'
  },
  statusBadge: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: 600,
    borderRadius: '4px',
    textTransform: 'uppercase' as const,
    letterSpacing: '0.05em'
  },
  statusPass: {
    backgroundColor: '#d1fae5',
    color: '#065f46'
  },
  statusWarning: {
    backgroundColor: '#fef3c7',
    color: '#92400e'
  },
  statusBlocked: {
    backgroundColor: '#fee2e2',
    color: '#991b1b'
  },
  loadingState: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    padding: '2rem',
    justifyContent: 'center',
    color: '#6b7280'
  },
  spinner: {
    display: 'inline-block',
    fontSize: '1.5rem',
    animation: 'spin 1s linear infinite'
  },
  errorState: {
    backgroundColor: '#fef2f2',
    border: '1px solid #fca5a5',
    borderRadius: '6px',
    padding: '1rem'
  },
  errorContent: {
    display: 'flex',
    gap: '0.75rem',
    alignItems: 'flex-start'
  },
  errorIcon: {
    fontSize: '1.25rem',
    flexShrink: 0
  },
  errorMessage: {
    fontSize: '0.875rem',
    color: '#991b1b',
    marginBottom: '0.75rem'
  },
  retryButton: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: 500,
    borderRadius: '4px',
    border: '1px solid #dc2626',
    backgroundColor: 'white',
    color: '#dc2626',
    cursor: 'pointer'
  },
  successState: {
    backgroundColor: '#f0fdf4',
    border: '1px solid #86efac',
    borderRadius: '6px',
    padding: '1rem',
    display: 'flex',
    gap: '0.75rem',
    alignItems: 'flex-start'
  },
  successIcon: {
    fontSize: '1.5rem',
    color: '#16a34a',
    flexShrink: 0
  },
  successTitle: {
    fontSize: '1rem',
    fontWeight: 600,
    color: '#166534',
    marginBottom: '0.25rem'
  },
  successMessage: {
    fontSize: '0.875rem',
    color: '#15803d'
  },
  errorsBlock: {
    backgroundColor: '#fff7ed',
    border: '1px solid #fb923c',
    borderRadius: '8px',
    padding: '1rem 1.25rem',
    marginTop: '0.5rem'
  },
  errorsBlockHeader: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    marginBottom: '0.75rem'
  },
  errorsBlockIcon: {
    fontSize: '1.1rem',
    flexShrink: 0
  },
  errorsBlockTitle: {
    fontSize: '0.9rem',
    fontWeight: 600,
    color: '#9a3412'
  },
  violationList: {
    listStyle: 'none',
    padding: 0,
    margin: 0,
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.4rem'
  },
  violationItem: {
    display: 'flex',
    gap: '0.5rem',
    alignItems: 'baseline',
    fontSize: '0.8rem',
    color: '#7c2d12'
  },
  violationCode: {
    fontFamily: 'monospace',
    fontWeight: 700,
    color: '#9a3412',
    flexShrink: 0
  },
  violationMessage: {
    fontSize: '0.875rem',
    color: '#111827',
    marginBottom: '0.5rem',
    lineHeight: 1.5
  },
  violationDetails: {
    display: 'flex',
    gap: '1rem',
    marginBottom: '0.5rem',
    flexWrap: 'wrap' as const
  },
  detailItem: {
    fontSize: '0.75rem',
    color: '#6b7280',
    backgroundColor: 'white',
    padding: '0.25rem 0.5rem',
    borderRadius: '4px',
    border: '1px solid #e5e7eb'
  },
  remediationHint: {
    fontSize: '0.75rem',
    color: '#059669',
    backgroundColor: '#ecfdf5',
    padding: '0.5rem',
    borderRadius: '4px',
    marginTop: '0.5rem',
    lineHeight: 1.5
  },
  remediationPlaceholder: {
    fontSize: '0.75rem',
    color: '#9ca3af',
    fontStyle: 'italic' as const,
    marginTop: '0.5rem'
  },
  timestamp: {
    fontSize: '0.75rem',
    color: '#9ca3af',
    marginTop: '1.5rem',
    textAlign: 'right' as const
  },
  srOnly: {
    position: 'absolute' as const,
    width: '1px',
    height: '1px',
    padding: 0,
    margin: '-1px',
    overflow: 'hidden',
    clip: 'rect(0, 0, 0, 0)',
    whiteSpace: 'nowrap' as const,
    border: 0
  }
}