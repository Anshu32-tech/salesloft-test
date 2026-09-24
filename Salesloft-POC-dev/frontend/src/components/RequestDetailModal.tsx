import { useState } from 'react'
import type { PendingShiftRequest } from '../types/shiftRequestReview.types'

interface RequestDetailModalProps {
  request: PendingShiftRequest | null
  onClose: () => void
  onApprove: (requestId: number, decisionNotes?: string) => Promise<void>
  onReject: (requestId: number, decisionNotes?: string) => Promise<void>
}

function RequestDetailModal({ request, onClose, onApprove, onReject }: RequestDetailModalProps) {
  const [decisionNotes, setDecisionNotes] = useState<string>('')
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false)
  const [actionError, setActionError] = useState<string | null>(null)
  const [actionSuccess, setActionSuccess] = useState<string | null>(null)

  if (!request) {
    return null
  }

  const formatDate = (dateString: string): string => {
    try {
      const date = new Date(dateString)
      return date.toLocaleDateString('en-US', { 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric' 
      })
    } catch {
      return dateString
    }
  }

  const formatTime = (timeString: string): string => {
    try {
      if (timeString.includes('T')) {
        const date = new Date(timeString)
        return date.toLocaleTimeString('en-US', { 
          hour: '2-digit', 
          minute: '2-digit',
          hour12: false
        })
      }
      return timeString
    } catch {
      return timeString
    }
  }

  const formatDateTime = (dateTimeString: string): string => {
    try {
      const date = new Date(dateTimeString)
      return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        hour12: false
      })
    } catch {
      return dateTimeString
    }
  }

  const handleApprove = async () => {
    setIsSubmitting(true)
    setActionError(null)
    setActionSuccess(null)
    try {
      await onApprove(request.requestId, decisionNotes || undefined)
      setActionSuccess('Request approved successfully')
      setTimeout(() => {
        onClose()
      }, 1500)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to approve request'
      setActionError(errorMessage)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleReject = async () => {
    setIsSubmitting(true)
    setActionError(null)
    setActionSuccess(null)
    try {
      await onReject(request.requestId, decisionNotes || undefined)
      setActionSuccess('Request rejected successfully')
      setTimeout(() => {
        onClose()
      }, 1500)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to reject request'
      setActionError(errorMessage)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Escape') {
      onClose()
    }
  }

  return (
    <div 
      style={styles.overlay} 
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
    >
      <div 
        style={styles.modal} 
        onClick={(e) => e.stopPropagation()}
        onKeyDown={handleKeyDown}
        tabIndex={-1}
      >
        <div style={styles.header}>
          <h2 id="modal-title" style={styles.title}>Shift Change Request Details</h2>
          <button
            onClick={onClose}
            style={styles.closeButton}
            aria-label="Close modal"
            disabled={isSubmitting}
          >
            ×
          </button>
        </div>

        <div style={styles.content}>
          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>Request Information</h3>
            <div style={styles.field}>
              <span style={styles.label}>Request ID:</span>
              <span style={styles.value}>{request.requestId}</span>
            </div>
            <div style={styles.field}>
              <span style={styles.label}>Status:</span>
              <span style={styles.statusBadge}>{request.status}</span>
            </div>
            <div style={styles.field}>
              <span style={styles.label}>Submitted:</span>
              <span style={styles.value}>{formatDateTime(request.submittedAt)}</span>
            </div>
          </div>

          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>Requester Details</h3>
            <div style={styles.field}>
              <span style={styles.label}>Name:</span>
              <span style={styles.value}>{request.requesterName}</span>
            </div>
            <div style={styles.field}>
              <span style={styles.label}>Staff ID:</span>
              <span style={styles.value}>{request.requesterStaffId}</span>
            </div>
          </div>

          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>Shift Details</h3>
            <div style={styles.field}>
              <span style={styles.label}>Shift ID:</span>
              <span style={styles.value}>{request.shiftId}</span>
            </div>
            <div style={styles.field}>
              <span style={styles.label}>Date:</span>
              <span style={styles.value}>{formatDate(request.shiftDate)}</span>
            </div>
            <div style={styles.field}>
              <span style={styles.label}>Time:</span>
              <span style={styles.value}>
                {formatTime(request.shiftStartTime)} - {formatTime(request.shiftEndTime)}
              </span>
            </div>
          </div>

          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>Request Details</h3>
            <div style={styles.field}>
              <span style={styles.label}>Request Type:</span>
              <span style={styles.value}>{request.requestType}</span>
            </div>
            <div style={styles.fieldVertical}>
              <span style={styles.label}>Request Notes:</span>
              <p style={styles.notes}>{request.requestNotes || 'No notes provided'}</p>
            </div>
          </div>

          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>Decision Notes (Optional)</h3>
            <textarea
              value={decisionNotes}
              onChange={(e) => setDecisionNotes(e.target.value)}
              placeholder="Add optional notes about your decision..."
              style={styles.textarea}
              rows={4}
              disabled={isSubmitting}
              aria-label="Decision notes"
            />
          </div>

          {actionError && (
            <div style={styles.errorMessage} role="alert">
              {actionError}
            </div>
          )}

          {actionSuccess && (
            <div style={styles.successMessage} role="status">
              {actionSuccess}
            </div>
          )}
        </div>

        <div style={styles.footer}>
          <button
            onClick={handleReject}
            style={styles.rejectButton}
            disabled={isSubmitting}
            aria-label="Reject shift change request"
          >
            {isSubmitting ? 'Processing...' : 'Reject'}
          </button>
          <button
            onClick={handleApprove}
            style={styles.approveButton}
            disabled={isSubmitting}
            aria-label="Approve shift change request"
          >
            {isSubmitting ? 'Processing...' : 'Approve'}
          </button>
        </div>
      </div>
    </div>
  )
}

const styles = {
  overlay: {
    position: 'fixed' as const,
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
    padding: '1rem'
  },
  modal: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)',
    maxWidth: '600px',
    width: '100%',
    maxHeight: '90vh',
    display: 'flex',
    flexDirection: 'column' as const,
    overflow: 'hidden'
  },
  header: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: '1.5rem',
    borderBottom: '1px solid #e5e7eb'
  },
  title: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#1f2937',
    margin: 0
  },
  closeButton: {
    fontSize: '2rem',
    fontWeight: '300',
    color: '#6b7280',
    backgroundColor: 'transparent',
    border: 'none',
    cursor: 'pointer',
    padding: '0',
    width: '2rem',
    height: '2rem',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: '4px',
    transition: 'background-color 0.15s'
  },
  content: {
    padding: '1.5rem',
    overflowY: 'auto' as const,
    flex: 1
  },
  section: {
    marginBottom: '1.5rem'
  },
  sectionTitle: {
    fontSize: '1rem',
    fontWeight: '600',
    color: '#374151',
    marginTop: 0,
    marginBottom: '0.75rem'
  },
  field: {
    display: 'flex',
    alignItems: 'center',
    marginBottom: '0.5rem'
  },
  fieldVertical: {
    display: 'flex',
    flexDirection: 'column' as const,
    marginBottom: '0.5rem'
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#6b7280',
    minWidth: '120px'
  },
  value: {
    fontSize: '0.875rem',
    color: '#1f2937'
  },
  statusBadge: {
    display: 'inline-block',
    padding: '0.25rem 0.75rem',
    fontSize: '0.75rem',
    fontWeight: '500',
    color: '#1f2937',
    backgroundColor: '#fef3c7',
    borderRadius: '9999px'
  },
  notes: {
    fontSize: '0.875rem',
    color: '#1f2937',
    margin: '0.5rem 0 0 0',
    padding: '0.75rem',
    backgroundColor: '#f9fafb',
    borderRadius: '4px',
    border: '1px solid #e5e7eb'
  },
  textarea: {
    width: '100%',
    padding: '0.75rem',
    fontSize: '0.875rem',
    color: '#1f2937',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    resize: 'vertical' as const,
    fontFamily: 'inherit'
  },
  footer: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'flex-end',
    gap: '0.75rem',
    padding: '1.5rem',
    borderTop: '1px solid #e5e7eb'
  },
  rejectButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#ef4444',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  approveButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#10b981',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  errorMessage: {
    padding: '0.75rem',
    fontSize: '0.875rem',
    color: '#991b1b',
    backgroundColor: '#fee2e2',
    border: '1px solid #fecaca',
    borderRadius: '4px',
    marginTop: '1rem'
  },
  successMessage: {
    padding: '0.75rem',
    fontSize: '0.875rem',
    color: '#065f46',
    backgroundColor: '#d1fae5',
    border: '1px solid #a7f3d0',
    borderRadius: '4px',
    marginTop: '1rem'
  }
}

export default RequestDetailModal