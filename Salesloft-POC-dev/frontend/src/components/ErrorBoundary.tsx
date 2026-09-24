import React, { Component, ErrorInfo, ReactNode } from 'react'
import { getLastCorrelationId } from '../utils/correlationId'

interface Props {
  children: ReactNode
}

interface State {
  hasError: boolean
  error: Error | null
  errorInfo: ErrorInfo | null
  correlationId: string | null
}

class ErrorBoundary extends Component<Props, State> {
  constructor(props: Props) {
    super(props)
    this.state = {
      hasError: false,
      error: null,
      errorInfo: null,
      correlationId: null
    }
  }

  static getDerivedStateFromError(error: Error): Partial<State> {
    return {
      hasError: true,
      error
    }
  }

  componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    const correlationId = getLastCorrelationId()
    
    console.error('Application Error Boundary caught error:', {
      error: error.message,
      stack: error.stack,
      componentStack: errorInfo.componentStack,
      correlationId: correlationId || 'N/A',
      timestamp: new Date().toISOString()
    })

    this.setState({
      error,
      errorInfo,
      correlationId
    })
  }

  render() {
    if (this.state.hasError) {
      return (
        <div
          role="alert"
          aria-live="assertive"
          style={styles.container}
        >
          <div style={styles.content}>
            <h1 style={styles.title}>Something went wrong</h1>
            <p style={styles.message}>
              We're sorry, but an unexpected error occurred. Our team has been notified.
            </p>
            {this.state.correlationId && (
              <div style={styles.correlationIdBox}>
                <p style={styles.correlationIdLabel}>
                  Reference ID for support:
                </p>
                <code style={styles.correlationIdValue} aria-label="Error reference ID">
                  {this.state.correlationId}
                </code>
              </div>
            )}
            <button
              onClick={() => window.location.href = '/'}
              style={styles.button}
              aria-label="Return to home page"
            >
              Return to Home
            </button>
            {process.env.NODE_ENV === 'development' && this.state.error && (
              <details style={styles.details}>
                <summary style={styles.summary}>Error Details (Development Only)</summary>
                <pre style={styles.errorStack}>
                  {this.state.error.toString()}
                  {this.state.errorInfo?.componentStack}
                </pre>
              </details>
            )}
          </div>
        </div>
      )
    }

    return this.props.children
  }
}

const styles = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#f5f5f5',
    padding: '1rem'
  },
  content: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
    maxWidth: '600px',
    width: '100%',
    textAlign: 'center' as const
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: 'bold',
    color: '#d32f2f',
    marginBottom: '1rem'
  },
  message: {
    fontSize: '1rem',
    color: '#666',
    marginBottom: '1.5rem',
    lineHeight: '1.5'
  },
  correlationIdBox: {
    backgroundColor: '#f5f5f5',
    padding: '1rem',
    borderRadius: '4px',
    marginBottom: '1.5rem',
    border: '1px solid #ddd'
  },
  correlationIdLabel: {
    fontSize: '0.875rem',
    color: '#666',
    marginBottom: '0.5rem',
    fontWeight: 'bold' as const
  },
  correlationIdValue: {
    display: 'block',
    fontSize: '0.875rem',
    fontFamily: 'monospace',
    color: '#333',
    backgroundColor: 'white',
    padding: '0.5rem',
    borderRadius: '4px',
    border: '1px solid #ddd',
    wordBreak: 'break-all' as const
  },
  button: {
    backgroundColor: '#1976d2',
    color: 'white',
    border: 'none',
    padding: '0.75rem 1.5rem',
    borderRadius: '4px',
    fontSize: '1rem',
    cursor: 'pointer',
    transition: 'background-color 0.2s'
  },
  details: {
    marginTop: '1.5rem',
    textAlign: 'left' as const,
    backgroundColor: '#f5f5f5',
    padding: '1rem',
    borderRadius: '4px'
  },
  summary: {
    cursor: 'pointer',
    fontWeight: 'bold' as const,
    marginBottom: '0.5rem'
  },
  errorStack: {
    fontSize: '0.75rem',
    overflow: 'auto',
    maxHeight: '200px',
    backgroundColor: 'white',
    padding: '0.5rem',
    borderRadius: '4px',
    border: '1px solid #ddd'
  }
}

export default ErrorBoundary