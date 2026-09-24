import { ReactNode } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

interface AppShellProps {
  children: ReactNode
}

function AppShell({ children }: AppShellProps) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const handleLogout = async () => {
    try {
      const authState = localStorage.getItem('vis_auth_state')
      if (authState) {
        const parsed = JSON.parse(authState)
        const token = parsed.token
        await fetch('/api/v1/auth/logout', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`
          }
        })
      }
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      logout()
      navigate('/login', { replace: true })
    }
  }

  const managerMenuItems = [
    { path: '/dashboard', label: 'Dashboard' },
    { path: '/staff', label: 'Staff Management' },
    { path: '/shifts', label: 'Shift Management' },
    { path: '/roster/weekly', label: 'Weekly Roster' },
    { path: '/manager/shift-requests', label: 'Shift Requests' },
    { path: '/reference-data', label: 'Reference Data' },
    { path: '/export', label: 'Export' },
    { path: '/manager/audit-history', label: 'Audit' }
  ]

  const staffMenuItems = [
    { path: '/my-schedule', label: 'My Schedule' },
    { path: '/request-history', label: 'Request History' }
  ]

  const menuItems = user?.role === 'FACILITY_MANAGER' ? managerMenuItems : staffMenuItems

  return (
    <div style={styles.container}>
      <nav style={styles.nav} role="navigation" aria-label="Main navigation">
        <div style={styles.navContent}>
          <div style={styles.brand}>
            <h1 style={styles.brandText}>VIS</h1>
          </div>
          <ul style={styles.menu} role="menubar">
            {menuItems.map((item) => (
              <li key={item.path} role="none">
                <button
                  onClick={() => navigate(item.path)}
                  style={{
                    ...styles.menuItem,
                    ...(location.pathname === item.path ? styles.menuItemActive : {})
                  }}
                  role="menuitem"
                  aria-current={location.pathname === item.path ? 'page' : undefined}
                >
                  {item.label}
                </button>
              </li>
            ))}
          </ul>
          <div style={styles.userSection}>
            <span style={styles.username}>{user?.username}</span>
            <button
              onClick={handleLogout}
              style={styles.logoutButton}
              aria-label="Logout from application"
            >
              Logout
            </button>
          </div>
        </div>
      </nav>
      <main style={styles.main} role="main">
        {children}
      </main>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    backgroundColor: '#f9fafb'
  },
  nav: {
    backgroundColor: '#1f2937',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  navContent: {
    maxWidth: '1280px',
    margin: '0 auto',
    padding: '0 1rem',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    height: '64px'
  },
  brand: {
    display: 'flex',
    alignItems: 'center'
  },
  brandText: {
    fontSize: '1.5rem',
    fontWeight: 'bold',
    color: 'white',
    margin: 0
  },
  menu: {
    display: 'flex',
    listStyle: 'none',
    margin: 0,
    padding: 0,
    gap: '0.5rem'
  },
  menuItem: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#d1d5db',
    backgroundColor: 'transparent',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.15s'
  },
  menuItemActive: {
    color: 'white',
    backgroundColor: '#374151'
  },
  userSection: {
    display: 'flex',
    alignItems: 'center',
    gap: '1rem'
  },
  username: {
    fontSize: '0.875rem',
    color: '#d1d5db'
  },
  logoutButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#1f2937',
    backgroundColor: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  main: {
    maxWidth: '1280px',
    margin: '0 auto',
    padding: '2rem 1rem'
  }
}

export default AppShell