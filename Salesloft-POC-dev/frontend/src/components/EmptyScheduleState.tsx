function EmptyScheduleState() {
  return (
    <div style={styles.container} role="status" aria-live="polite">
      <div style={styles.iconContainer}>
        <svg
          style={styles.icon}
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
          xmlns="http://www.w3.org/2000/svg"
          aria-hidden="true"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={2}
            d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"
          />
        </svg>
      </div>
      <h2 style={styles.title}>No Upcoming Shifts</h2>
      <p style={styles.message}>
        You don't have any shifts scheduled for the next 4 weeks.
      </p>
      <p style={styles.submessage}>
        Check back later or contact your manager if you believe this is an error.
      </p>
    </div>
  )
}

const styles = {
  container: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    justifyContent: 'center',
    padding: '4rem 2rem',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    textAlign: 'center' as const
  },
  iconContainer: {
    marginBottom: '1.5rem'
  },
  icon: {
    width: '64px',
    height: '64px',
    color: '#9ca3af'
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: '600',
    color: '#1f2937',
    marginBottom: '0.5rem'
  },
  message: {
    fontSize: '1rem',
    color: '#6b7280',
    marginBottom: '0.5rem',
    maxWidth: '400px'
  },
  submessage: {
    fontSize: '0.875rem',
    color: '#9ca3af',
    maxWidth: '400px'
  }
}

export default EmptyScheduleState