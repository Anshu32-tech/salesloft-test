import type { PendingShiftRequest } from '../types/shiftRequestReview.types'

interface PendingRequestTableProps {
  requests: PendingShiftRequest[]
  onSelectRequest: (request: PendingShiftRequest) => void
}

function PendingRequestTable({ requests, onSelectRequest }: PendingRequestTableProps) {
  const formatDate = (dateString: string): string => {
    try {
      const date = new Date(dateString)
      return date.toLocaleDateString('en-US', { 
        year: 'numeric', 
        month: 'short', 
        day: 'numeric' 
      })
    } catch {
      return dateString
    }
  }

  const formatTime = (timeString: string): string => {
    try {
      if (timeString.includes('T')) {
        const date = new Date(timeString)
        return date.toLocaleTimeString('en-US', { 
          hour: '2-digit', 
          minute: '2-digit',
          hour12: false
        })
      }
      return timeString
    } catch {
      return timeString
    }
  }

  const formatDateTime = (dateTimeString: string): string => {
    try {
      const date = new Date(dateTimeString)
      return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        hour12: false
      })
    } catch {
      return dateTimeString
    }
  }

  if (requests.length === 0) {
    return (
      <div style={styles.emptyState}>
        <p style={styles.emptyText}>No pending shift requests</p>
      </div>
    )
  }

  return (
    <div style={styles.tableContainer}>
      <table style={styles.table} role="table" aria-label="Pending shift change requests">
        <thead>
          <tr style={styles.headerRow}>
            <th style={styles.headerCell}>Request ID</th>
            <th style={styles.headerCell}>Status</th>
            <th style={styles.headerCell}>Requester</th>
            <th style={styles.headerCell}>Shift Date</th>
            <th style={styles.headerCell}>Shift Time</th>
            <th style={styles.headerCell}>Request Type</th>
            <th style={styles.headerCell}>Submitted</th>
            <th style={styles.headerCell}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {requests.map((request) => (
            <tr 
              key={request.requestId} 
              style={styles.bodyRow}
              role="row"
            >
              <td style={styles.bodyCell}>{request.requestId}</td>
              <td style={styles.bodyCell}>
                <span style={styles.statusBadge}>{request.status}</span>
              </td>
              <td style={styles.bodyCell}>{request.requesterName}</td>
              <td style={styles.bodyCell}>{formatDate(request.shiftDate)}</td>
              <td style={styles.bodyCell}>
                {formatTime(request.shiftStartTime)} - {formatTime(request.shiftEndTime)}
              </td>
              <td style={styles.bodyCell}>{request.requestType}</td>
              <td style={styles.bodyCell}>{formatDateTime(request.submittedAt)}</td>
              <td style={styles.bodyCell}>
                <button
                  onClick={() => onSelectRequest(request)}
                  style={styles.viewButton}
                  aria-label={`View details for request ${request.requestId}`}
                >
                  View Details
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

const styles = {
  tableContainer: {
    overflowX: 'auto' as const,
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const,
    fontSize: '0.875rem'
  },
  headerRow: {
    backgroundColor: '#f9fafb',
    borderBottom: '2px solid #e5e7eb'
  },
  headerCell: {
    padding: '0.75rem 1rem',
    textAlign: 'left' as const,
    fontWeight: '600',
    color: '#374151',
    fontSize: '0.875rem'
  },
  bodyRow: {
    borderBottom: '1px solid #e5e7eb',
    transition: 'background-color 0.15s'
  },
  bodyCell: {
    padding: '0.75rem 1rem',
    color: '#1f2937'
  },
  statusBadge: {
    display: 'inline-block',
    padding: '0.25rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#1f2937',
    backgroundColor: '#fef3c7',
    borderRadius: '9999px'
  },
  viewButton: {
    padding: '0.375rem 0.75rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#3b82f6',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  emptyState: {
    backgroundColor: 'white',
    padding: '3rem 2rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    textAlign: 'center' as const
  },
  emptyText: {
    fontSize: '1rem',
    color: '#6b7280',
    margin: 0
  }
}

export default PendingRequestTable