import React, { Component, ErrorInfo, ReactNode } from 'react'
import { getLastCorrelationId } from '../utils/correlationId'

interface Props {
  children: ReactNode
  workspaceName?: string
}

interface State {
  hasError: boolean
  error: Error | null
  errorInfo: ErrorInfo | null
  correlationId: string | null
}

class WorkspaceErrorBoundary extends Component<Props, State> {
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
    const workspaceName = this.props.workspaceName || 'Unknown Workspace'
    
    console.error('Workspace Error Boundary caught error:', {
      workspace: workspaceName,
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

  handleReset = () => {
    this.setState({
      hasError: false,
      error: null,
      errorInfo: null,
      correlationId: null
    })
  }

  render() {
    if (this.state.hasError) {
      const workspaceName = this.props.workspaceName || 'this workspace'
      
      return (
        <div
          role="alert"
          aria-live="assertive"
          style={styles.container}
        >
          <div style={styles.content}>
            <h2 style={styles.title}>Workspace Error</h2>
            <p style={styles.message}>
              An error occurred in {workspaceName}. You can try again or return to the previous page.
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
            <div style={styles.buttonGroup}>
              <button
                onClick={this.handleReset}
                style={styles.primaryButton}
                aria-label="Try again"
              >
                Try Again
              </button>
              <button
                onClick={() => window.history.back()}
                style={styles.secondaryButton}
                aria-label="Go back to previous page"
              >
                Go Back
              </button>
            </div>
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
    minHeight: '400px',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#f5f5f5',
    padding: '2rem',
    borderRadius: '8px'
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
    fontSize: '1.25rem',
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
  buttonGroup: {
    display: 'flex',
    gap: '1rem',
    justifyContent: 'center',
    flexWrap: 'wrap' as const
  },
  primaryButton: {
    backgroundColor: '#1976d2',
    color: 'white',
    border: 'none',
    padding: '0.75rem 1.5rem',
    borderRadius: '4px',
    fontSize: '1rem',
    cursor: 'pointer',
    transition: 'background-color 0.2s'
  },
  secondaryButton: {
    backgroundColor: 'white',
    color: '#1976d2',
    border: '2px solid #1976d2',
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

export default WorkspaceErrorBoundary