import { useState } from 'react'
import type { ShiftChangeRequestCreate } from '../types/shiftRequest.types'
import { createShiftRequest } from '../api/shiftRequestApi'

interface ShiftRequestFormProps {
  shiftId: number
  shiftDate: string
  shiftTime: string
  role: string
  onSuccess: () => void
}

function ShiftRequestForm({ shiftId, shiftDate, shiftTime, role, onSuccess }: ShiftRequestFormProps) {
  const [reason, setReason] = useState('')
  const [requestedChangeDetails, setRequestedChangeDetails] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState(false)
  const [validationError, setValidationError] = useState<string | null>(null)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    
    setValidationError(null)
    setError(null)
    setSuccess(false)

    if (!reason.trim()) {
      setValidationError('Reason is required')
      return
    }

    if (reason.trim().length < 10) {
      setValidationError('Reason must be at least 10 characters')
      return
    }

    setLoading(true)

    try {
      const requestData: ShiftChangeRequestCreate = {
        shiftId,
        reason: reason.trim(),
        requestedChangeDetails: requestedChangeDetails.trim() || undefined
      }

      await createShiftRequest(requestData)
      
      setSuccess(true)
      setReason('')
      setRequestedChangeDetails('')
      
      setTimeout(() => {
        onSuccess()
      }, 1500)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to submit shift change request'
      setError(errorMessage)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={styles.container}>
      <h2 style={styles.heading}>Request Shift Change</h2>
      
      <div style={styles.shiftInfoCard}>
        <h3 style={styles.shiftInfoHeading}>Current Shift Details</h3>
        <div style={styles.shiftInfoGrid}>
          <div style={styles.shiftInfoItem}>
            <span style={styles.shiftInfoLabel}>Date:</span>
            <span style={styles.shiftInfoValue}>{new Date(shiftDate).toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}</span>
          </div>
          <div style={styles.shiftInfoItem}>
            <span style={styles.shiftInfoLabel}>Time:</span>
            <span style={styles.shiftInfoValue}>{shiftTime}</span>
          </div>
          <div style={styles.shiftInfoItem}>
            <span style={styles.shiftInfoLabel}>Role:</span>
            <span style={styles.shiftInfoValue}>{role}</span>
          </div>
        </div>
      </div>

      <form onSubmit={handleSubmit} style={styles.form}>
        <div style={styles.formGroup}>
          <label htmlFor="reason" style={styles.label}>
            Reason for Change Request <span style={styles.required}>*</span>
          </label>
          <textarea
            id="reason"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            style={{
              ...styles.textarea,
              ...(validationError ? styles.inputError : {})
            }}
            placeholder="Please provide a detailed reason for your shift change request (minimum 10 characters)"
            rows={4}
            disabled={loading}
            aria-required="true"
            aria-invalid={!!validationError}
            aria-describedby={validationError ? 'reason-error' : undefined}
          />
          {validationError && (
            <span id="reason-error" style={styles.errorText} role="alert">
              {validationError}
            </span>
          )}
        </div>

        <div style={styles.formGroup}>
          <label htmlFor="requestedChangeDetails" style={styles.label}>
            Additional Details (Optional)
          </label>
          <textarea
            id="requestedChangeDetails"
            value={requestedChangeDetails}
            onChange={(e) => setRequestedChangeDetails(e.target.value)}
            style={styles.textarea}
            placeholder="Any additional context or preferred alternatives"
            rows={3}
            disabled={loading}
          />
        </div>

        {error && (
          <div style={styles.errorContainer} role="alert" aria-live="assertive">
            <span style={styles.errorIcon}>⚠️</span>
            <span>{error}</span>
          </div>
        )}

        {success && (
          <div style={styles.successContainer} role="status" aria-live="polite">
            <span style={styles.successIcon}>✓</span>
            <span>Shift change request submitted successfully!</span>
          </div>
        )}

        <div style={styles.buttonGroup}>
          <button
            type="submit"
            style={{
              ...styles.submitButton,
              ...(loading ? styles.submitButtonDisabled : {})
            }}
            disabled={loading}
            aria-busy={loading}
          >
            {loading ? 'Submitting...' : 'Submit Request'}
          </button>
        </div>
      </form>
    </div>
  )
}

const styles = {
  container: {
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    padding: '1.5rem',
    marginBottom: '2rem'
  },
  heading: {
    fontSize: '1.25rem',
    fontWeight: '600',
    color: '#1f2937',
    marginBottom: '1.5rem'
  },
  shiftInfoCard: {
    backgroundColor: '#f9fafb',
    border: '1px solid #e5e7eb',
    borderRadius: '6px',
    padding: '1rem',
    marginBottom: '1.5rem'
  },
  shiftInfoHeading: {
    fontSize: '0.875rem',
    fontWeight: '600',
    color: '#374151',
    marginBottom: '0.75rem',
    textTransform: 'uppercase' as const
  },
  shiftInfoGrid: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem'
  },
  shiftInfoItem: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center'
  },
  shiftInfoLabel: {
    fontSize: '0.875rem',
    color: '#6b7280'
  },
  shiftInfoValue: {
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#1f2937'
  },
  form: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.25rem'
  },
  formGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem'
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151'
  },
  required: {
    color: '#dc2626'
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
    fontFamily: 'inherit',
    lineHeight: '1.5'
  },
  inputError: {
    borderColor: '#dc2626'
  },
  errorText: {
    fontSize: '0.75rem',
    color: '#dc2626',
    marginTop: '0.25rem'
  },
  errorContainer: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    padding: '0.75rem',
    backgroundColor: '#fef2f2',
    border: '1px solid #fecaca',
    borderRadius: '4px',
    fontSize: '0.875rem',
    color: '#991b1b'
  },
  errorIcon: {
    fontSize: '1.25rem'
  },
  successContainer: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    padding: '0.75rem',
    backgroundColor: '#f0fdf4',
    border: '1px solid #bbf7d0',
    borderRadius: '4px',
    fontSize: '0.875rem',
    color: '#166534'
  },
  successIcon: {
    fontSize: '1.25rem',
    fontWeight: 'bold'
  },
  buttonGroup: {
    display: 'flex',
    justifyContent: 'flex-end',
    marginTop: '0.5rem'
  },
  submitButton: {
    padding: '0.75rem 1.5rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  submitButtonDisabled: {
    backgroundColor: '#93c5fd',
    cursor: 'not-allowed'
  }
}

export default ShiftRequestForm