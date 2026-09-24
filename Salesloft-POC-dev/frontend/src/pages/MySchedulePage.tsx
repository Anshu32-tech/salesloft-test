import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { getMySchedule } from '../api/scheduleApi'
import type { ScheduleResponse } from '../types/schedule.types'
import ScheduleList from '../components/ScheduleList'
import EmptyScheduleState from '../components/EmptyScheduleState'

function MySchedulePage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [scheduleData, setScheduleData] = useState<ScheduleResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadSchedule = async () => {
    setLoading(true)
    setError(null)
    try {
      const data = await getMySchedule()
      setScheduleData(data)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to load schedule'
      setError(errorMessage)
      
      if (errorMessage.includes('authentication') || errorMessage.includes('token')) {
        navigate('/session-expired', { replace: true })
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadSchedule()
  }, [])

  const handleRefresh = () => {
    loadSchedule()
  }

  const handleRequestChange = (shift: any) => {
    navigate('/shift-requests', {
      state: {
        shiftId: parseInt(shift.shiftId),
        shiftDate: shift.date,
        shiftTime: `${shift.startTime} - ${shift.endTime}`,
        role: shift.role
      }
    })
  }

  return (
    <div style={styles.container}>
      <header style={styles.header} role="banner">
        <div>
          <h1 style={styles.title}>My Schedule</h1>
          <p style={styles.subtitle}>
            Welcome, {user?.username} | {user?.facilityScope?.facilityName}
          </p>
          {scheduleData && (
            <p style={styles.dateRange}>
              Showing shifts from {new Date(scheduleData.dateRangeStart).toLocaleDateString()} to {new Date(scheduleData.dateRangeEnd).toLocaleDateString()}
            </p>
          )}
        </div>
        <button
          onClick={handleRefresh}
          style={styles.refreshButton}
          disabled={loading}
          aria-label="Refresh schedule"
        >
          {loading ? 'Loading...' : 'Refresh'}
        </button>
      </header>
      
      <main style={styles.main} role="main">
        {loading && (
          <div style={styles.loadingContainer} role="status" aria-live="polite">
            <div style={styles.spinner}></div>
            <p style={styles.loadingText}>Loading your schedule...</p>
          </div>
        )}

        {error && !loading && (
          <div style={styles.errorContainer} role="alert" aria-live="assertive">
            <h2 style={styles.errorTitle}>Unable to Load Schedule</h2>
            <p style={styles.errorText}>{error}</p>
            <button onClick={handleRefresh} style={styles.retryButton}>
              Try Again
            </button>
          </div>
        )}

        {!loading && !error && scheduleData && scheduleData.shifts.length === 0 && (
          <EmptyScheduleState />
        )}

        {!loading && !error && scheduleData && scheduleData.shifts.length > 0 && (
          <ScheduleList shifts={scheduleData.shifts} onRequestChange={handleRequestChange} />
        )}
      </main>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    backgroundColor: '#f9fafb'
  },
  header: {
    backgroundColor: 'white',
    padding: '1.5rem 2rem',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    marginBottom: '2rem',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start'
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: 'bold',
    color: '#1f2937',
    marginBottom: '0.25rem'
  },
  subtitle: {
    fontSize: '0.875rem',
    color: '#6b7280',
    marginBottom: '0.5rem'
  },
  dateRange: {
    fontSize: '0.875rem',
    color: '#374151',
    fontWeight: '500'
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
  main: {
    maxWidth: '1200px',
    margin: '0 auto',
    padding: '0 1rem'
  },
  loadingContainer: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    justifyContent: 'center',
    padding: '4rem 2rem',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  spinner: {
    width: '48px',
    height: '48px',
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
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    textAlign: 'center' as const
  },
  errorTitle: {
    fontSize: '1.25rem',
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
  }
}

export default MySchedulePage