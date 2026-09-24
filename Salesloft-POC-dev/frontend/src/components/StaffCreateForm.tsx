import { useState, FormEvent } from 'react'
import type { StaffCreateRequest } from '../types/staff.types'

interface StaffCreateFormProps {
  onSubmit: (request: StaffCreateRequest) => Promise<void>
  onCancel: () => void
  isLoading: boolean
}

function StaffCreateForm({ onSubmit, onCancel, isLoading }: StaffCreateFormProps) {
  const [formData, setFormData] = useState<StaffCreateRequest>({
    name: '',
    contact: '',
    role: '',
    employmentStatus: ''
  })
  const [validationErrors, setValidationErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState<string | null>(null)

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {}

    if (!formData.name.trim()) {
      errors.name = 'Name is required'
    }

    if (!formData.contact.trim()) {
      errors.contact = 'Contact is required'
    }

    if (!formData.role) {
      errors.role = 'Role is required'
    }

    if (!formData.employmentStatus) {
      errors.employmentStatus = 'Employment status is required'
    }

    setValidationErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setServerError(null)

    if (!validateForm()) {
      return
    }

    try {
      await onSubmit(formData)
    } catch (err) {
      if (err instanceof Error) {
        setServerError(err.message)
      } else {
        setServerError('Failed to create staff member')
      }
    }
  }

  const handleInputChange = (field: keyof StaffCreateRequest, value: string) => {
    setFormData(prev => ({ ...prev, [field]: value }))
    if (validationErrors[field]) {
      setValidationErrors(prev => {
        const updated = { ...prev }
        delete updated[field]
        return updated
      })
    }
  }

  return (
    <form onSubmit={handleSubmit} style={styles.form}>
      <h2 style={styles.title}>Add New Staff Member</h2>

      {serverError && (
        <div style={styles.errorBanner} role="alert">
          {serverError}
        </div>
      )}

      <div style={styles.fieldGroup}>
        <label htmlFor="name" style={styles.label}>
          Name <span style={styles.required}>*</span>
        </label>
        <input
          id="name"
          type="text"
          value={formData.name}
          onChange={(e) => handleInputChange('name', e.target.value)}
          style={{
            ...styles.input,
            ...(validationErrors.name ? styles.inputError : {})
          }}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!validationErrors.name}
          aria-describedby={validationErrors.name ? 'name-error' : undefined}
        />
        {validationErrors.name && (
          <span id="name-error" style={styles.errorText} role="alert">
            {validationErrors.name}
          </span>
        )}
      </div>

      <div style={styles.fieldGroup}>
        <label htmlFor="contact" style={styles.label}>
          Contact <span style={styles.required}>*</span>
        </label>
        <input
          id="contact"
          type="text"
          value={formData.contact}
          onChange={(e) => handleInputChange('contact', e.target.value)}
          style={{
            ...styles.input,
            ...(validationErrors.contact ? styles.inputError : {})
          }}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!validationErrors.contact}
          aria-describedby={validationErrors.contact ? 'contact-error' : undefined}
        />
        {validationErrors.contact && (
          <span id="contact-error" style={styles.errorText} role="alert">
            {validationErrors.contact}
          </span>
        )}
      </div>

      <div style={styles.fieldGroup}>
        <label htmlFor="role" style={styles.label}>
          Role <span style={styles.required}>*</span>
        </label>
        <select
          id="role"
          value={formData.role}
          onChange={(e) => handleInputChange('role', e.target.value)}
          style={{
            ...styles.select,
            ...(validationErrors.role ? styles.inputError : {})
          }}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!validationErrors.role}
          aria-describedby={validationErrors.role ? 'role-error' : undefined}
        >
          <option value="">Select a role</option>
          <option value="NURSE">Nurse</option>
          <option value="DOCTOR">Doctor</option>
          <option value="TECHNICIAN">Technician</option>
          <option value="ADMINISTRATOR">Administrator</option>
        </select>
        {validationErrors.role && (
          <span id="role-error" style={styles.errorText} role="alert">
            {validationErrors.role}
          </span>
        )}
      </div>

      <div style={styles.fieldGroup}>
        <label htmlFor="employmentStatus" style={styles.label}>
          Employment Status <span style={styles.required}>*</span>
        </label>
        <select
          id="employmentStatus"
          value={formData.employmentStatus}
          onChange={(e) => handleInputChange('employmentStatus', e.target.value)}
          style={{
            ...styles.select,
            ...(validationErrors.employmentStatus ? styles.inputError : {})
          }}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!validationErrors.employmentStatus}
          aria-describedby={validationErrors.employmentStatus ? 'employmentStatus-error' : undefined}
        >
          <option value="">Select employment status</option>
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
          <option value="ON_LEAVE">On Leave</option>
        </select>
        {validationErrors.employmentStatus && (
          <span id="employmentStatus-error" style={styles.errorText} role="alert">
            {validationErrors.employmentStatus}
          </span>
        )}
      </div>

      <div style={styles.actions}>
        <button
          type="button"
          onClick={onCancel}
          style={styles.cancelButton}
          disabled={isLoading}
        >
          Cancel
        </button>
        <button
          type="submit"
          style={styles.submitButton}
          disabled={isLoading}
        >
          {isLoading ? 'Saving...' : 'Save'}
        </button>
      </div>
    </form>
  )
}

const styles = {
  form: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
    maxWidth: '500px',
    margin: '0 auto'
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: '600',
    marginBottom: '1.5rem',
    color: '#1f2937'
  },
  errorBanner: {
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    padding: '0.75rem',
    borderRadius: '4px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  fieldGroup: {
    marginBottom: '1.25rem'
  },
  label: {
    display: 'block',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151',
    marginBottom: '0.5rem'
  },
  required: {
    color: '#dc2626'
  },
  input: {
    width: '100%',
    padding: '0.5rem 0.75rem',
    fontSize: '1rem',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    boxSizing: 'border-box' as const,
    transition: 'border-color 0.15s'
  },
  select: {
    width: '100%',
    padding: '0.5rem 0.75rem',
    fontSize: '1rem',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    boxSizing: 'border-box' as const,
    backgroundColor: 'white',
    transition: 'border-color 0.15s'
  },
  inputError: {
    borderColor: '#dc2626'
  },
  errorText: {
    display: 'block',
    fontSize: '0.75rem',
    color: '#dc2626',
    marginTop: '0.25rem'
  },
  actions: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.75rem',
    marginTop: '1.5rem'
  },
  cancelButton: {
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
  submitButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  }
}

export default StaffCreateForm