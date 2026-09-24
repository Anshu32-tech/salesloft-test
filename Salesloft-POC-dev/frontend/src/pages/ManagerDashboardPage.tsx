import { useAuth } from '../hooks/useAuth'

function ManagerDashboardPage() {
  const { user } = useAuth()

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <div>
          <h1 style={styles.title}>Manager Dashboard</h1>
          <p style={styles.subtitle}>
            Welcome, {user?.username} | {user?.facilityScope?.facilityName}
          </p>
        </div>
      </header>
      
      <main style={styles.main}>
        <div style={styles.card}>
          <h2 style={styles.cardTitle}>Facility Overview</h2>
          <p style={styles.cardText}>
            This is a placeholder for the facility manager dashboard. 
            Future features will include roster management, staff scheduling, 
            and facility operations overview.
          </p>
        </div>
        
        <div style={styles.card}>
          <h2 style={styles.cardTitle}>Quick Actions</h2>
          <ul style={styles.list}>
            <li style={styles.listItem}>View Staff Roster</li>
            <li style={styles.listItem}>Manage Schedules</li>
            <li style={styles.listItem}>Generate Reports</li>
            <li style={styles.listItem}>Facility Settings</li>
          </ul>
        </div>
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
    marginBottom: '2rem'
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
  main: {
    maxWidth: '1200px',
    margin: '0 auto'
  },
  card: {
    backgroundColor: 'white',
    padding: '1.5rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    marginBottom: '1.5rem'
  },
  cardTitle: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#1f2937',
    marginBottom: '1rem'
  },
  cardText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    lineHeight: '1.5'
  },
  list: {
    listStyle: 'none',
    padding: 0,
    margin: 0
  },
  listItem: {
    padding: '0.75rem',
    fontSize: '0.875rem',
    color: '#374151',
    borderBottom: '1px solid #e5e7eb',
    cursor: 'pointer'
  }
}

export default ManagerDashboardPage