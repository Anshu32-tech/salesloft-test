import { useState, useEffect } from 'react'
import { useAuth } from '../hooks/useAuth'
import { getRosterByWeek } from '../api/rosterApi'
import type { RosterResponse } from '../types/roster.types'
import RosterExportButton from '../components/RosterExportButton'

function getIsoWeekString(d: Date): string {
  const date = new Date(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()))
  const dayNum = date.getUTCDay() || 7
  date.setUTCDate(date.getUTCDate() + 4 - dayNum)
  const yearStart = new Date(Date.UTC(date.getUTCFullYear(), 0, 1))
  const weekNo = Math.ceil((((date.getTime() - yearStart.getTime()) / 86400000) + 1) / 7)
  const weekStr = weekNo < 10 ? `0${weekNo}` : `${weekNo}`
  return `${date.getUTCFullYear()}-W${weekStr}`
}

export default function ExportPage() {
  const { user } = useAuth()
  const [weekIdentifier, setWeekIdentifier] = useState('')
  const [roster, setRoster] = useState<RosterResponse | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const defaultWeek = getIsoWeekString(new Date())
    setWeekIdentifier(defaultWeek)
    if (user?.facilityScope?.facilityId) {
      loadRoster(defaultWeek, user.facilityScope.facilityId.toString())
    }
  }, [user])

  const loadRoster = async (week: string, facilityId: string) => {
    setIsLoading(true)
    setError(null)
    try {
      const data = await getRosterByWeek(week, facilityId)
      setRoster(data)
    } catch (err: any) {
      setRoster(null)
      setError(err.message || 'Failed to load roster for the selected week')
    } finally {
      setIsLoading(false)
    }
  }

  const handleWeekChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newWeek = e.target.value
    setWeekIdentifier(newWeek)
    if (user?.facilityScope?.facilityId) {
      loadRoster(newWeek, user.facilityScope.facilityId.toString())
    }
  }

  const isFacilityManager = user?.role === 'FACILITY_MANAGER'

  if (!isFacilityManager) {
    return (
      <div style={styles.container}>
        <div style={styles.accessDeniedCard}>
          <h2>Access Denied</h2>
          <p>Exporting roster data is restricted to Facility Managers only.</p>
        </div>
      </div>
    )
  }

  const isFinalized = roster?.status === 'FINALIZED' || roster?.status === 'PUBLISHED'

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <div>
          <h1 style={styles.title}>Roster CSV Export</h1>
          <p style={styles.subtitle}>
            Export offline-consumable finalized and published rosters with secure authorization and audit logging.
          </p>
        </div>

        <div style={styles.weekSelectorCard}>
          <label htmlFor="export-week-input" style={styles.label}>
            Target Week:
          </label>
          <input
            id="export-week-input"
            type="week"
            value={weekIdentifier}
            onChange={handleWeekChange}
            style={styles.weekInput}
            aria-label="Select week for export"
          />
        </div>
      </header>

      {user?.facilityScope && (
        <div style={styles.scopeBanner}>
          <span>🏢 Facility: <strong>{user.facilityScope.facilityName || `ID #${user.facilityScope.facilityId}`}</strong></span>
          <span>📅 Selected Week: <strong>{weekIdentifier}</strong></span>
        </div>
      )}

      {isLoading ? (
        <div style={styles.card} role="status">
          <p style={styles.loadingText}>Loading roster details...</p>
        </div>
      ) : error ? (
        <div style={{ ...styles.card, ...styles.errorCard }} role="alert">
          <span style={styles.errorIcon}>⚠️</span>
          <div>
            <h3 style={styles.errorTitle}>Error Loading Roster</h3>
            <p style={styles.errorMessage}>{error}</p>
          </div>
        </div>
      ) : roster ? (
        <div style={styles.contentGrid}>
          <div style={styles.card}>
            <div style={styles.cardHeader}>
              <h2 style={styles.cardTitle}>Roster Summary</h2>
              <span
                style={{
                  ...styles.statusBadge,
                  backgroundColor:
                    roster.status === 'PUBLISHED'
                      ? '#dcfce7'
                      : roster.status === 'FINALIZED'
                      ? '#dbeafe'
                      : '#fef3c7',
                  color:
                    roster.status === 'PUBLISHED'
                      ? '#166534'
                      : roster.status === 'FINALIZED'
                      ? '#1e40af'
                      : '#92400e'
                }}
              >
                STATUS: {roster.status}
              </span>
            </div>

            <div style={styles.detailsGrid}>
              <div style={styles.detailItem}>
                <span style={styles.detailLabel}>Roster ID</span>
                <span style={styles.detailValue}>#{roster.rosterId}</span>
              </div>
              <div style={styles.detailItem}>
                <span style={styles.detailLabel}>Week</span>
                <span style={styles.detailValue}>{roster.weekIdentifier}</span>
              </div>
              <div style={styles.detailItem}>
                <span style={styles.detailLabel}>Version</span>
                <span style={styles.detailValue}>v{roster.version}</span>
              </div>
              <div style={styles.detailItem}>
                <span style={styles.detailLabel}>Total Assignments</span>
                <span style={styles.detailValue}>{roster.assignments.length} shifts</span>
              </div>
            </div>

            <div style={styles.actionDivider} />

            {!isFinalized && (
              <div style={styles.warningBox} role="status">
                <span style={styles.warningIcon}>🔒</span>
                <div>
                  <strong>Export Blocked for Draft Roster</strong>
                  <p style={{ margin: '0.25rem 0 0 0', fontSize: '0.875rem' }}>
                    Per business rule FR9 and security policies, roster export is restricted to Finalized or Published rosters.
                    Please publish the roster in the Weekly Roster workspace before exporting.
                  </p>
                </div>
              </div>
            )}

            <div style={styles.exportActionContainer}>
              <RosterExportButton
                rosterId={roster.rosterId}
                rosterStatus={roster.status}
                disabled={!isFinalized}
              />
            </div>
          </div>

          <div style={styles.card}>
            <h2 style={styles.cardTitle}>Export Specification & Audit Compliance</h2>
            <ul style={styles.specList}>
              <li><strong>Authorization:</strong> Strictly restricted to Facility Manager users within the facility scope.</li>
              <li><strong>Audit Event:</strong> Every export action records an audit entry with user identity, timestamp, byte size, and row count.</li>
              <li><strong>Export Format:</strong> Standard CSV containing complete shift dates, times, types, staff names, roles, and qualifications.</li>
              <li><strong>Secure Download:</strong> Uses authenticated API streams to prevent unauthorized file URL exposure.</li>
            </ul>
          </div>
        </div>
      ) : (
        <div style={styles.card}>
          <p style={{ margin: 0, color: '#6b7280' }}>No roster found for week {weekIdentifier}.</p>
        </div>
      )}
    </div>
  )
}

const styles = {
  container: {
    padding: '2rem',
    maxWidth: '1200px',
    margin: '0 auto',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.5rem'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    flexWrap: 'wrap' as const,
    gap: '1rem'
  },
  title: {
    fontSize: '1.75rem',
    fontWeight: 700,
    color: '#111827',
    margin: 0
  },
  subtitle: {
    fontSize: '0.95rem',
    color: '#4b5563',
    marginTop: '0.25rem'
  },
  weekSelectorCard: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    backgroundColor: '#ffffff',
    padding: '0.75rem 1rem',
    borderRadius: '8px',
    border: '1px solid #e5e7eb',
    boxShadow: '0 1px 2px rgba(0, 0, 0, 0.05)'
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: 600,
    color: '#374151'
  },
  weekInput: {
    padding: '0.5rem 0.75rem',
    borderRadius: '6px',
    border: '1px solid #d1d5db',
    fontSize: '0.875rem'
  },
  scopeBanner: {
    display: 'flex',
    gap: '2rem',
    backgroundColor: '#f3f4f6',
    padding: '0.75rem 1.25rem',
    borderRadius: '6px',
    fontSize: '0.875rem',
    color: '#374151',
    borderLeft: '4px solid #3b82f6'
  },
  contentGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
    gap: '1.5rem'
  },
  card: {
    backgroundColor: '#ffffff',
    borderRadius: '10px',
    padding: '1.5rem',
    border: '1px solid #e5e7eb',
    boxShadow: '0 1px 3px rgba(0, 0, 0, 0.1)',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.25rem'
  },
  cardHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center'
  },
  cardTitle: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: '#111827',
    margin: 0
  },
  statusBadge: {
    padding: '0.25rem 0.75rem',
    borderRadius: '9999px',
    fontSize: '0.75rem',
    fontWeight: 700,
    letterSpacing: '0.05em'
  },
  detailsGrid: {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: '1rem',
    backgroundColor: '#f9fafb',
    padding: '1rem',
    borderRadius: '8px'
  },
  detailItem: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem'
  },
  detailLabel: {
    fontSize: '0.75rem',
    color: '#6b7280',
    textTransform: 'uppercase' as const,
    fontWeight: 600
  },
  detailValue: {
    fontSize: '0.95rem',
    fontWeight: 600,
    color: '#111827'
  },
  actionDivider: {
    height: '1px',
    backgroundColor: '#e5e7eb',
    margin: '0.5rem 0'
  },
  warningBox: {
    display: 'flex',
    gap: '0.75rem',
    backgroundColor: '#fffbeb',
    border: '1px solid #fde68a',
    color: '#92400e',
    padding: '1rem',
    borderRadius: '8px'
  },
  warningIcon: {
    fontSize: '1.25rem',
    flexShrink: 0
  },
  exportActionContainer: {
    display: 'flex',
    justifyContent: 'flex-end',
    alignItems: 'center'
  },
  specList: {
    margin: 0,
    paddingLeft: '1.25rem',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.75rem',
    fontSize: '0.875rem',
    color: '#4b5563',
    lineHeight: 1.5
  },
  loadingText: {
    color: '#6b7280',
    margin: 0
  },
  errorCard: {
    backgroundColor: '#fef2f2',
    borderColor: '#fca5a5',
    display: 'flex',
    flexDirection: 'row' as const,
    gap: '1rem'
  },
  errorIcon: {
    fontSize: '1.5rem',
    color: '#dc2626'
  },
  errorTitle: {
    fontSize: '1rem',
    fontWeight: 600,
    color: '#991b1b',
    margin: 0
  },
  errorMessage: {
    fontSize: '0.875rem',
    color: '#b91c1c',
    margin: '0.25rem 0 0 0'
  },
  accessDeniedCard: {
    backgroundColor: '#ffffff',
    padding: '2rem',
    borderRadius: '8px',
    textAlign: 'center' as const,
    border: '1px solid #e5e7eb'
  }
}
