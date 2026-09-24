import { useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

function AccessDeniedPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { user } = useAuth()
  
  const state = location.state as { from?: string, requiredRole?: string, actualRole?: string } | null;

  const handleGoBack = () => {
    const destination = user?.role === 'FACILITY_MANAGER' ? '/dashboard' : '/my-schedule'
    navigate(destination, { replace: true })
  }

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <div style={styles.iconContainer}>
          <svg
            style={styles.icon}
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
            aria-hidden="true"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"
            />
          </svg>
        </div>
        <h1 style={styles.title}>Access Denied</h1>
        <p style={styles.message}>
          You do not have permission to access this page. Your current role does not allow access to this resource.
          <br /><br />
          Debug Info: <br />
          User Role: {user?.role || 'undefined'} <br />
          Attempted Path: {state?.from || 'unknown'} <br />
          Required Role: {state?.requiredRole || 'unknown'} <br />
          User Object: {JSON.stringify(user)}
        </p>
        <button
          onClick={handleGoBack}
          style={styles.button}
          aria-label="Return to your dashboard"
        >
          Return to Dashboard
        </button>
      </div>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#f9fafb',
    padding: '1rem'
  },
  card: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
    width: '100%',
    maxWidth: '500px',
    textAlign: 'center' as const
  },
  iconContainer: {
    display: 'flex',
    justifyContent: 'center',
    marginBottom: '1.5rem'
  },
  icon: {
    width: '64px',
    height: '64px',
    color: '#ef4444'
  },
  title: {
    fontSize: '1.875rem',
    fontWeight: 'bold',
    color: '#1f2937',
    marginBottom: '1rem'
  },
  message: {
    fontSize: '1rem',
    color: '#6b7280',
    lineHeight: '1.5',
    marginBottom: '2rem'
  },
  button: {
    padding: '0.75rem 1.5rem',
    fontSize: '1rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  }
}

export default AccessDeniedPage