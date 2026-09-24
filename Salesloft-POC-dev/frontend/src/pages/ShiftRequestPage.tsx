import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import ShiftRequestForm from '../components/ShiftRequestForm'
import ShiftRequestHistory from '../components/ShiftRequestHistory'

function ShiftRequestPage() {
  const { user } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [refreshKey, setRefreshKey] = useState(0)

  const shiftContext = location.state as {
    shiftId?: number
    shiftDate?: string
    shiftTime?: string
    role?: string
  } | null

  const handleRequestSuccess = () => {
    navigate('/request-history')
  }

  const handleBackToSchedule = () => {
    navigate('/my-schedule')
  }

  return (
    <div style={styles.container}>
      <header style={styles.header} role="banner">
        <div>
          <h1 style={styles.title}>Shift Change Request</h1>
          <p style={styles.subtitle}>
            {user?.username} | {user?.facilityScope?.facilityName}
          </p>
        </div>
        <button
          onClick={handleBackToSchedule}
          style={styles.backButton}
          aria-label="Back to My Schedule"
        >
          ← Back to Schedule
        </button>
      </header>

      <main style={styles.main} role="main">
        {shiftContext?.shiftId && shiftContext?.shiftDate && shiftContext?.shiftTime && shiftContext?.role ? (
          <ShiftRequestForm
            shiftId={shiftContext.shiftId}
            shiftDate={shiftContext.shiftDate}
            shiftTime={shiftContext.shiftTime}
            role={shiftContext.role}
            onSuccess={handleRequestSuccess}
          />
        ) : (
          <div style={styles.noShiftSelected}>
            <div style={styles.noShiftIcon}>ℹ️</div>
            <h2 style={styles.noShiftTitle}>No Shift Selected</h2>
            <p style={styles.noShiftText}>
              Please select a shift from your schedule to request a change.
            </p>
            <button onClick={handleBackToSchedule} style={styles.selectShiftButton}>
              Go to My Schedule
            </button>
          </div>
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
    color: '#6b7280'
  },
  backButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  main: {
    maxWidth: '1200px',
    margin: '0 auto',
    padding: '0 1rem'
  },
  noShiftSelected: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    padding: '3rem 2rem',
    marginBottom: '2rem',
    textAlign: 'center' as const
  },
  noShiftIcon: {
    fontSize: '3rem',
    marginBottom: '1rem'
  },
  noShiftTitle: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#374151',
    marginBottom: '0.5rem'
  },
  noShiftText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    marginBottom: '1.5rem'
  },
  selectShiftButton: {
    padding: '0.75rem 1.5rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer'
  }
}

export default ShiftRequestPage