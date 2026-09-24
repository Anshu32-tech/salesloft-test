import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { getMyShiftRequests } from '../api/shiftRequestApi'
import type { ShiftChangeRequestHistory } from '../types/shiftRequest.types'

function ShiftRequestHistory() {
  const navigate = useNavigate()
  const [requests, setRequests] = useState<ShiftChangeRequestHistory[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadRequests = async () => {
    setLoading(true)
    setError(null)
    try {
      const data = await getMyShiftRequests()
      setRequests(data.requests)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to load request history'
      setError(errorMessage)
      
      if (errorMessage.includes('authentication') || errorMessage.includes('token')) {
        navigate('/session-expired', { replace: true })
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadRequests()
  }, [])

  const formatDate = (dateString: string) => {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', { 
      year: 'numeric', 
      month: 'short', 
      day: 'numeric' 
    })
  }

  const formatDateTime = (dateTimeString: string) => {
    const date = new Date(dateTimeString)
    return date.toLocaleString('en-US', { 
      year: 'numeric', 
      month: 'short', 
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  const getStatusStyle = (status: string) => {
    switch (status.toUpperCase()) {
      case 'SUBMITTED':
        return { ...styles.statusBadge, backgroundColor: '#dbeafe', color: '#1e40af' }
      case 'APPROVED':
        return { ...styles.statusBadge, backgroundColor: '#dcfce7', color: '#166534' }
      case 'REJECTED':
        return { ...styles.statusBadge, backgroundColor: '#fee2e2', color: '#991b1b' }
      case 'PENDING':
        return { ...styles.statusBadge, backgroundColor: '#fef3c7', color: '#92400e' }
      default:
        return { ...styles.statusBadge, backgroundColor: '#f3f4f6', color: '#374151' }
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h2 style={styles.heading}>Request History</h2>
        <button
          onClick={loadRequests}
          style={styles.refreshButton}
          disabled={loading}
          aria-label="Refresh request history"
        >
          {loading ? 'Loading...' : 'Refresh'}
        </button>
      </div>

      {loading && (
        <div style={styles.loadingContainer} role="status" aria-live="polite">
          <div style={styles.spinner}></div>
          <p style={styles.loadingText}>Loading your request history...</p>
        </div>
      )}

      {error && !loading && (
        <div style={styles.errorContainer} role="alert" aria-live="assertive">
          <h3 style={styles.errorTitle}>Unable to Load Request History</h3>
          <p style={styles.errorText}>{error}</p>
          <button onClick={loadRequests} style={styles.retryButton}>
            Try Again
          </button>
        </div>
      )}

      {!loading && !error && requests.length === 0 && (
        <div style={styles.emptyState}>
          <div style={styles.emptyIcon}>📋</div>
          <h3 style={styles.emptyTitle}>No Requests Yet</h3>
          <p style={styles.emptyText}>
            You haven't submitted any shift change requests. When you do, they'll appear here.
          </p>
        </div>
      )}

      {!loading && !error && requests.length > 0 && (
        <div style={styles.listContainer} role="list" aria-label="Shift change request history">
          {requests.map((request) => (
            <article 
              key={request.id} 
              style={styles.requestCard}
              role="listitem"
            >
              <div style={styles.requestHeader}>
                <div style={styles.requestIdContainer}>
                  <span style={styles.requestIdLabel}>Request #</span>
                  <span style={styles.requestIdValue}>{request.id}</span>
                </div>
                <div style={getStatusStyle(request.status)}>
                  {request.status}
                </div>
              </div>

              <div style={styles.shiftDetailsSection}>
                <h4 style={styles.sectionTitle}>Shift Details</h4>
                <div style={styles.detailsGrid}>
                  <div style={styles.detailItem}>
                    <span style={styles.detailLabel}>Date:</span>
                    <span style={styles.detailValue}>{formatDate(request.shiftDetails.shiftDate)}</span>
                  </div>
                  <div style={styles.detailItem}>
                    <span style={styles.detailLabel}>Time:</span>
                    <span style={styles.detailValue}>{request.shiftDetails.shiftTime}</span>
                  </div>
                  <div style={styles.detailItem}>
                    <span style={styles.detailLabel}>Role:</span>
                    <span style={styles.detailValue}>{request.shiftDetails.role}</span>
                  </div>
                </div>
              </div>

              <div style={styles.reasonSection}>
                <h4 style={styles.sectionTitle}>Reason</h4>
                <p style={styles.reasonText}>{request.reason}</p>
              </div>

              <div style={styles.timestampSection}>
                <div style={styles.timestampItem}>
                  <span style={styles.timestampLabel}>Submitted:</span>
                  <span style={styles.timestampValue}>{formatDateTime(request.submittedAt)}</span>
                </div>
                {request.reviewedAt && (
                  <div style={styles.timestampItem}>
                    <span style={styles.timestampLabel}>Reviewed:</span>
                    <span style={styles.timestampValue}>{formatDateTime(request.reviewedAt)}</span>
                  </div>
                )}
                {request.reviewedBy && (
                  <div style={styles.timestampItem}>
                    <span style={styles.timestampLabel}>Reviewed By:</span>
                    <span style={styles.timestampValue}>Manager ID: {request.reviewedBy}</span>
                  </div>
                )}
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  )
}

const styles = {
  container: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    padding: '1.5rem'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem'
  },
  heading: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#1f2937'
  },
  refreshButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  loadingContainer: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    justifyContent: 'center',
    padding: '3rem 2rem'
  },
  spinner: {
    width: '40px',
    height: '40px',
    border: '4px solid #e5e7eb',
    borderTop: '4px solid #2563eb',
    borderRadius: '50%',
    animation: 'spin 1s linear infinite'
  },
  loadingText: {
    marginTop: '1rem',
    fontSize: '0.875rem',
    color: '#6b7280'
  },
  errorContainer: {
    padding: '2rem',
    textAlign: 'center' as const
  },
  errorTitle: {
    fontSize: '1.125rem',
    fontWeight: '600',
    color: '#dc2626',
    marginBottom: '0.5rem'
  },
  errorText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    marginBottom: '1.5rem'
  },
  retryButton: {
    padding: '0.5rem 1.5rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer'
  },
  emptyState: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    justifyContent: 'center',
    padding: '3rem 2rem',
    textAlign: 'center' as const
  },
  emptyIcon: {
    fontSize: '3rem',
    marginBottom: '1rem'
  },
  emptyTitle: {
    fontSize: '1.125rem',
    fontWeight: '600',
    color: '#374151',
    marginBottom: '0.5rem'
  },
  emptyText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    maxWidth: '400px'
  },
  listContainer: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem'
  },
  requestCard: {
    padding: '1.25rem',
    backgroundColor: '#f9fafb',
    border: '1px solid #e5e7eb',
    borderRadius: '6px'
  },
  requestHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1rem',
    paddingBottom: '0.75rem',
    borderBottom: '1px solid #e5e7eb'
  },
  requestIdContainer: {
    display: 'flex',
    alignItems: 'baseline',
    gap: '0.5rem'
  },
  requestIdLabel: {
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#6b7280',
    textTransform: 'uppercase' as const
  },
  requestIdValue: {
    fontSize: '1rem',
    fontWeight: '600',
    color: '#1f2937'
  },
  statusBadge: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: '600',
    borderRadius: '9999px',
    textTransform: 'uppercase' as const
  },
  shiftDetailsSection: {
    marginBottom: '1rem'
  },
  sectionTitle: {
    fontSize: '0.875rem',
    fontWeight: '600',
    color: '#374151',
    marginBottom: '0.5rem'
  },
  detailsGrid: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.375rem'
  },
  detailItem: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center'
  },
  detailLabel: {
    fontSize: '0.875rem',
    color: '#6b7280'
  },
  detailValue: {
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#1f2937'
  },
  reasonSection: {
    marginBottom: '1rem',
    paddingTop: '0.75rem',
    borderTop: '1px solid #e5e7eb'
  },
  reasonText: {
    fontSize: '0.875rem',
    color: '#374151',
    lineHeight: '1.5'
  },
  timestampSection: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.375rem',
    paddingTop: '0.75rem',
    borderTop: '1px solid #e5e7eb'
  },
  timestampItem: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center'
  },
  timestampLabel: {
    fontSize: '0.75rem',
    color: '#6b7280'
  },
  timestampValue: {
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#374151'
  }
}

export default ShiftRequestHistory