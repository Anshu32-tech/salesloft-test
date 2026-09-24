import { ReactNode, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { validateSession } from '../api/sessionApi'

interface AuthGuardProps {
  children: ReactNode
}

function AuthGuard({ children }: AuthGuardProps) {
  const { isAuthenticated, user, setAuthState, logout } = useAuth()
  const navigate = useNavigate()
  const [isValidating, setIsValidating] = useState(true)

  useEffect(() => {
    const validate = async () => {
      if (!isAuthenticated) {
        setIsValidating(false)
        return
      }

      try {
        const response = await validateSession()
        if (response.sessionValid) {
          setAuthState({
            userId: response.userId,
            username: response.username,
            role: response.role,
            facilityScope: response.facilityScope,
            token: user?.token || '',
            expiresAt: response.expiresAt
          })
        } else {
          logout()
          navigate('/session-expired', { replace: true })
        }
      } catch (error) {
        logout()
        navigate('/session-expired', { replace: true })
      } finally {
        setIsValidating(false)
      }
    }

    validate()
  }, [])

  if (isValidating) {
    return (
      <div style={styles.loadingContainer}>
        <div style={styles.spinner} role="status" aria-live="polite">
          <span style={styles.srOnly}>Validating session...</span>
        </div>
      </div>
    )
  }

  return <>{children}</>
}

const styles = {
  loadingContainer: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#f9fafb'
  },
  spinner: {
    width: '48px',
    height: '48px',
    border: '4px solid #e5e7eb',
    borderTop: '4px solid #2563eb',
    borderRadius: '50%',
    animation: 'spin 1s linear infinite'
  },
  srOnly: {
    position: 'absolute' as const,
    width: '1px',
    height: '1px',
    padding: '0',
    margin: '-1px',
    overflow: 'hidden',
    clip: 'rect(0, 0, 0, 0)',
    whiteSpace: 'nowrap' as const,
    borderWidth: '0'
  }
}

export default AuthGuard