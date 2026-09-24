import { useState, useEffect } from 'react'
import AuditTable from '../components/AuditTable'
import AuditFilterForm from '../components/AuditFilterForm'
import { retrieveAuditEntries } from '../api/auditApi'
import { AuditEntry, AuditFilters } from '../types/audit.types'

function AuditHistoryPage() {
  const [auditEntries, setAuditEntries] = useState<AuditEntry[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [filters, setFilters] = useState<AuditFilters>({})
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  useEffect(() => {
    loadAuditEntries()
  }, [filters, page])

  async function loadAuditEntries() {
    setLoading(true)
    setError(null)
    
    try {
      const response = await retrieveAuditEntries(filters, page, size)
      setAuditEntries(response.content)
      setTotalPages(response.totalPages)
      setTotalElements(response.totalElements)
    } catch (err) {
      if (err instanceof Error) {
        setError(err.message)
      } else {
        setError('An unexpected error occurred while loading audit entries')
      }
      setAuditEntries([])
    } finally {
      setLoading(false)
    }
  }

  function handleFilterSubmit(newFilters: AuditFilters) {
    setFilters(newFilters)
    setPage(0)
  }

  function handleFilterReset() {
    setFilters({})
    setPage(0)
  }

  function handlePageChange(newPage: number) {
    setPage(newPage)
  }

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Audit History</h1>
        <p style={styles.subtitle}>
          View and filter audit events for your facility
        </p>
      </div>

      <div style={styles.filterSection}>
        <AuditFilterForm
          onSubmit={handleFilterSubmit}
          onReset={handleFilterReset}
          initialFilters={filters}
        />
      </div>

      <div style={styles.tableSection}>
        {loading && (
          <div style={styles.loadingState}>
            <div style={styles.spinner} role="status" aria-live="polite">
              <span style={styles.srOnly}>Loading audit entries...</span>
            </div>
            <p style={styles.loadingText}>Loading audit entries...</p>
          </div>
        )}

        {error && !loading && (
          <div style={styles.errorState} role="alert">
            <h3 style={styles.errorTitle}>Error Loading Audit Entries</h3>
            <p style={styles.errorMessage}>{error}</p>
            <button
              onClick={loadAuditEntries}
              style={styles.retryButton}
              aria-label="Retry loading audit entries"
            >
              Retry
            </button>
          </div>
        )}

        {!loading && !error && auditEntries.length === 0 && (
          <div style={styles.emptyState}>
            <p style={styles.emptyText}>
              No audit entries found matching the selected filters.
            </p>
            <button
              onClick={handleFilterReset}
              style={styles.clearFiltersButton}
              aria-label="Clear all filters"
            >
              Clear Filters
            </button>
          </div>
        )}

        {!loading && !error && auditEntries.length > 0 && (
          <AuditTable
            entries={auditEntries}
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            onPageChange={handlePageChange}
          />
        )}
      </div>
    </div>
  )
}

const styles = {
  container: {
    padding: '2rem',
    maxWidth: '1400px',
    margin: '0 auto'
  },
  header: {
    marginBottom: '2rem'
  },
  title: {
    fontSize: '2rem',
    fontWeight: 600,
    color: '#1a1a1a',
    margin: '0 0 0.5rem 0'
  },
  subtitle: {
    fontSize: '1rem',
    color: '#666',
    margin: 0
  },
  filterSection: {
    backgroundColor: 'white',
    padding: '1.5rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    marginBottom: '2rem'
  },
  tableSection: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    minHeight: '400px'
  },
  loadingState: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    justifyContent: 'center',
    padding: '4rem 2rem',
    textAlign: 'center' as const
  },
  spinner: {
    width: '48px',
    height: '48px',
    border: '4px solid #f3f3f3',
    borderTop: '4px solid #1976d2',
    borderRadius: '50%',
    animation: 'spin 1s linear infinite',
    marginBottom: '1rem'
  },
  srOnly: {
    position: 'absolute' as const,
    width: '1px',
    height: '1px',
    padding: 0,
    margin: '-1px',
    overflow: 'hidden',
    clip: 'rect(0,0,0,0)',
    whiteSpace: 'nowrap' as const,
    border: 0
  },
  loadingText: {
    fontSize: '1rem',
    color: '#666'
  },
  errorState: {
    padding: '3rem 2rem',
    textAlign: 'center' as const
  },
  errorTitle: {
    fontSize: '1.25rem',
    fontWeight: 600,
    color: '#d32f2f',
    marginBottom: '0.5rem'
  },
  errorMessage: {
    fontSize: '1rem',
    color: '#666',
    marginBottom: '1.5rem'
  },
  retryButton: {
    padding: '0.75rem 1.5rem',
    fontSize: '1rem',
    fontWeight: 500,
    color: 'white',
    backgroundColor: '#1976d2',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.2s'
  },
  emptyState: {
    padding: '3rem 2rem',
    textAlign: 'center' as const
  },
  emptyText: {
    fontSize: '1rem',
    color: '#666',
    marginBottom: '1.5rem'
  },
  clearFiltersButton: {
    padding: '0.75rem 1.5rem',
    fontSize: '1rem',
    fontWeight: 500,
    color: '#1976d2',
    backgroundColor: 'white',
    border: '1px solid #1976d2',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.2s'
  }
}

export default AuditHistoryPage