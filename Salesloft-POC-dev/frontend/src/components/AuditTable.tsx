import { AuditEntry } from '../types/audit.types'

interface AuditTableProps {
  entries: AuditEntry[]
  currentPage: number
  totalPages: number
  totalElements: number
  onPageChange: (page: number) => void
}

function AuditTable({ entries, currentPage, totalPages, totalElements, onPageChange }: AuditTableProps) {
  function formatTimestamp(timestamp: string): string {
    try {
      const date = new Date(timestamp)
      return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    } catch {
      return timestamp
    }
  }

  function handlePreviousPage() {
    if (currentPage > 0) {
      onPageChange(currentPage - 1)
    }
  }

  function handleNextPage() {
    if (currentPage < totalPages - 1) {
      onPageChange(currentPage + 1)
    }
  }

  const startEntry = currentPage * entries.length + 1
  const endEntry = Math.min(startEntry + entries.length - 1, totalElements)

  return (
    <div style={styles.container}>
      <div style={styles.tableWrapper}>
        <table style={styles.table} role="table" aria-label="Audit entries table">
          <thead>
            <tr style={styles.headerRow}>
              <th style={styles.headerCell} scope="col">Timestamp</th>
              <th style={styles.headerCell} scope="col">Actor</th>
              <th style={styles.headerCell} scope="col">Action Type</th>
              <th style={styles.headerCell} scope="col">Entity Type</th>
              <th style={styles.headerCell} scope="col">Entity ID</th>
              <th style={styles.headerCell} scope="col">Result Status</th>
              <th style={styles.headerCell} scope="col">Summary</th>
            </tr>
          </thead>
          <tbody>
            {entries.map((entry) => (
              <tr key={entry.id} style={styles.bodyRow}>
                <td style={styles.bodyCell}>{formatTimestamp(entry.timestamp)}</td>
                <td style={styles.bodyCell}>{entry.actor}</td>
                <td style={styles.bodyCell}>{entry.actionType}</td>
                <td style={styles.bodyCell}>{entry.entityType}</td>
                <td style={styles.bodyCell}>{entry.entityIdentifier}</td>
                <td style={styles.bodyCell}>
                  <span style={getStatusStyle(entry.resultStatus)}>
                    {entry.resultStatus}
                  </span>
                </td>
                <td style={styles.bodyCell}>{entry.contextualSummary}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {totalPages > 1 && (
        <div style={styles.pagination} role="navigation" aria-label="Pagination">
          <div style={styles.paginationInfo}>
            Showing {startEntry} to {endEntry} of {totalElements} entries
          </div>
          <div style={styles.paginationControls}>
            <button
              onClick={handlePreviousPage}
              disabled={currentPage === 0}
              style={{
                ...styles.paginationButton,
                ...(currentPage === 0 ? styles.paginationButtonDisabled : {})
              }}
              aria-label="Go to previous page"
            >
              Previous
            </button>
            <span style={styles.pageIndicator}>
              Page {currentPage + 1} of {totalPages}
            </span>
            <button
              onClick={handleNextPage}
              disabled={currentPage >= totalPages - 1}
              style={{
                ...styles.paginationButton,
                ...(currentPage >= totalPages - 1 ? styles.paginationButtonDisabled : {})
              }}
              aria-label="Go to next page"
            >
              Next
            </button>
          </div>
        </div>
      )}
    </div>
  )
}

function getStatusStyle(status: string) {
  const baseStyle = {
    padding: '0.25rem 0.75rem',
    borderRadius: '12px',
    fontSize: '0.875rem',
    fontWeight: 500
  }

  switch (status.toUpperCase()) {
    case 'SUCCESS':
      return {
        ...baseStyle,
        backgroundColor: '#e8f5e9',
        color: '#2e7d32'
      }
    case 'FAILURE':
      return {
        ...baseStyle,
        backgroundColor: '#ffebee',
        color: '#c62828'
      }
    case 'PARTIAL':
      return {
        ...baseStyle,
        backgroundColor: '#fff3e0',
        color: '#e65100'
      }
    default:
      return {
        ...baseStyle,
        backgroundColor: '#f5f5f5',
        color: '#616161'
      }
  }
}

const styles = {
  container: {
    padding: '1.5rem'
  },
  tableWrapper: {
    overflowX: 'auto' as const,
    marginBottom: '1.5rem'
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const,
    fontSize: '0.875rem'
  },
  headerRow: {
    backgroundColor: '#f5f5f5',
    borderBottom: '2px solid #e0e0e0'
  },
  headerCell: {
    padding: '0.75rem 1rem',
    textAlign: 'left' as const,
    fontWeight: 600,
    color: '#424242',
    whiteSpace: 'nowrap' as const
  },
  bodyRow: {
    borderBottom: '1px solid #e0e0e0',
    transition: 'background-color 0.2s'
  },
  bodyCell: {
    padding: '0.75rem 1rem',
    color: '#616161',
    verticalAlign: 'top' as const
  },
  pagination: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingTop: '1rem',
    borderTop: '1px solid #e0e0e0',
    flexWrap: 'wrap' as const,
    gap: '1rem'
  },
  paginationInfo: {
    fontSize: '0.875rem',
    color: '#616161'
  },
  paginationControls: {
    display: 'flex',
    alignItems: 'center',
    gap: '1rem'
  },
  paginationButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: 500,
    color: '#1976d2',
    backgroundColor: 'white',
    border: '1px solid #1976d2',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.2s'
  },
  paginationButtonDisabled: {
    color: '#bdbdbd',
    borderColor: '#e0e0e0',
    cursor: 'not-allowed',
    opacity: 0.6
  },
  pageIndicator: {
    fontSize: '0.875rem',
    color: '#616161',
    fontWeight: 500
  }
}

export default AuditTable