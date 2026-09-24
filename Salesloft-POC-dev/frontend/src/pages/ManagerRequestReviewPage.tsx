import { useState } from 'react'
import { useAuth } from '../hooks/useAuth'
import { useManagerRequestReview } from '../hooks/useManagerRequestReview'
import PendingRequestTable from '../components/PendingRequestTable'
import RequestDetailModal from '../components/RequestDetailModal'

function ManagerRequestReviewPage() {
  const { user } = useAuth()
  const [statusFilter, setStatusFilter] = useState<string>('SUBMITTED')
  
  const {
    requests,
    isLoading,
    error,
    selectedRequest,
    selectRequest,
    handleApprove,
    handleReject
  } = useManagerRequestReview(user?.facilityScope?.facilityId, statusFilter)

  const handleApproveWrapper = async (requestId: number, decisionNotes?: string) => {
    await handleApprove(requestId, decisionNotes)
  }

  const handleRejectWrapper = async (requestId: number, decisionNotes?: string) => {
    await handleReject(requestId, decisionNotes)
  }

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Shift Change Requests</h1>
        <p style={styles.subtitle}>Review and manage pending shift change requests</p>
      </div>

      <div style={styles.filterSection}>
        <label htmlFor="status-filter" style={styles.filterLabel}>
          Filter by Status:
        </label>
        <select
          id="status-filter"
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          style={styles.filterSelect}
          aria-label="Filter requests by status"
        >
          <option value="SUBMITTED">Submitted</option>
          <option value="PENDING">Pending</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      {isLoading && (
        <div style={styles.loadingState}>
          <p style={styles.loadingText}>Loading pending requests...</p>
        </div>
      )}

      {error && (
        <div style={styles.errorState} role="alert">
          <p style={styles.errorText}>{error}</p>
        </div>
      )}

      {!isLoading && !error && (
        <PendingRequestTable 
          requests={requests} 
          onSelectRequest={selectRequest}
        />
      )}

      <RequestDetailModal
        request={selectedRequest}
        onClose={() => selectRequest(null)}
        onApprove={handleApproveWrapper}
        onReject={handleRejectWrapper}
      />
    </div>
  )
}

const styles = {
  container: {
    maxWidth: '1200px',
    margin: '0 auto'
  },
  header: {
    marginBottom: '2rem'
  },
  title: {
    fontSize: '1.875rem',
    fontWeight: '700',
    color: '#1f2937',
    margin: '0 0 0.5rem 0'
  },
  subtitle: {
    fontSize: '1rem',
    color: '#6b7280',
    margin: 0
  },
  filterSection: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    marginBottom: '1.5rem',
    padding: '1rem',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  filterLabel: {
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151'
  },
  filterSelect: {
    padding: '0.5rem 0.75rem',
    fontSize: '0.875rem',
    color: '#1f2937',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    cursor: 'pointer'
  },
  loadingState: {
    backgroundColor: 'white',
    padding: '3rem 2rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    textAlign: 'center' as const
  },
  loadingText: {
    fontSize: '1rem',
    color: '#6b7280',
    margin: 0
  },
  errorState: {
    backgroundColor: '#fee2e2',
    padding: '1rem',
    borderRadius: '8px',
    border: '1px solid #fecaca'
  },
  errorText: {
    fontSize: '0.875rem',
    color: '#991b1b',
    margin: 0
  }
}

export default ManagerRequestReviewPage