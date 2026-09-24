import { useState, useEffect, useRef } from 'react'
import type { StaffResponse, StaffUpdateRequest } from '../types/staff.types'

interface StaffEditFormProps {
  staff: StaffResponse
  onSubmit: (staffId: number, data: StaffUpdateRequest) => Promise<void>
  onCancel: () => void
  isLoading: boolean
}

function StaffEditForm({ staff, onSubmit, onCancel, isLoading }: StaffEditFormProps) {
  const [formData, setFormData] = useState<StaffUpdateRequest>({
    name: staff.name,
    contact: staff.contact,
    role: staff.role,
    employmentStatus: staff.employmentStatus
  })
  const [errors, setErrors] = useState<Partial<Record<keyof StaffUpdateRequest, string>>>({})
  const [submitError, setSubmitError] = useState<string | null>(null)
  const firstInputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    if (firstInputRef.current) {
      firstInputRef.current.focus()
    }
  }, [])

  const validateForm = (): boolean => {
    const newErrors: Partial<Record<keyof StaffUpdateRequest, string>> = {}

    if (!formData.name.trim()) {
      newErrors.name = 'Name is required'
    } else if (formData.name.length > 100) {
      newErrors.name = 'Name must not exceed 100 characters'
    }

    if (!formData.contact.trim()) {
      newErrors.contact = 'Contact is required'
    } else if (formData.contact.length > 100) {
      newErrors.contact = 'Contact must not exceed 100 characters'
    }

    if (!formData.role.trim()) {
      newErrors.role = 'Role is required'
    } else if (formData.role.length > 50) {
      newErrors.role = 'Role must not exceed 50 characters'
    }

    if (!formData.employmentStatus) {
      newErrors.employmentStatus = 'Employment status is required'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setSubmitError(null)

    if (!validateForm()) {
      return
    }

    try {
      await onSubmit(staff.id, formData)
    } catch (err) {
      if (err instanceof Error) {
        setSubmitError(err.message)
      } else {
        setSubmitError('Failed to update staff member')
      }
    }
  }

  const handleChange = (field: keyof StaffUpdateRequest, value: string) => {
    setFormData(prev => ({ ...prev, [field]: value }))
    if (errors[field]) {
      setErrors(prev => ({ ...prev, [field]: undefined }))
    }
  }

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Escape') {
      onCancel()
    }
  }

  return (
    <div style={styles.overlay} role="dialog" aria-modal="true" aria-labelledby="edit-form-title">
      <div style={styles.modal} onKeyDown={handleKeyDown}>
        <div style={styles.header}>
          <h2 id="edit-form-title" style={styles.title}>Edit Staff Member</h2>
          <button
            onClick={onCancel}
            style={styles.closeButton}
            aria-label="Close edit form"
            disabled={isLoading}
          >
            ×
          </button>
        </div>

        <form onSubmit={handleSubmit} style={styles.form}>
          {submitError && (
            <div style={styles.errorBanner} role="alert">
              {submitError}
            </div>
          )}

          <div style={styles.formGroup}>
            <label htmlFor="name" style={styles.label}>
              Name <span style={styles.required}>*</span>
            </label>
            <input
              ref={firstInputRef}
              id="name"
              type="text"
              value={formData.name}
              onChange={(e) => handleChange('name', e.target.value)}
              style={{
                ...styles.input,
                ...(errors.name ? styles.inputError : {})
              }}
              disabled={isLoading}
              aria-invalid={!!errors.name}
              aria-describedby={errors.name ? 'name-error' : undefined}
            />
            {errors.name && (
              <span id="name-error" style={styles.errorText} role="alert">
                {errors.name}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="contact" style={styles.label}>
              Contact <span style={styles.required}>*</span>
            </label>
            <input
              id="contact"
              type="text"
              value={formData.contact}
              onChange={(e) => handleChange('contact', e.target.value)}
              style={{
                ...styles.input,
                ...(errors.contact ? styles.inputError : {})
              }}
              disabled={isLoading}
              aria-invalid={!!errors.contact}
              aria-describedby={errors.contact ? 'contact-error' : undefined}
            />
            {errors.contact && (
              <span id="contact-error" style={styles.errorText} role="alert">
                {errors.contact}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="role" style={styles.label}>
              Role <span style={styles.required}>*</span>
            </label>
            <input
              id="role"
              type="text"
              value={formData.role}
              onChange={(e) => handleChange('role', e.target.value)}
              style={{
                ...styles.input,
                ...(errors.role ? styles.inputError : {})
              }}
              disabled={isLoading}
              aria-invalid={!!errors.role}
              aria-describedby={errors.role ? 'role-error' : undefined}
            />
            {errors.role && (
              <span id="role-error" style={styles.errorText} role="alert">
                {errors.role}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="employmentStatus" style={styles.label}>
              Employment Status <span style={styles.required}>*</span>
            </label>
            <select
              id="employmentStatus"
              value={formData.employmentStatus}
              onChange={(e) => handleChange('employmentStatus', e.target.value)}
              style={{
                ...styles.select,
                ...(errors.employmentStatus ? styles.inputError : {})
              }}
              disabled={isLoading}
              aria-invalid={!!errors.employmentStatus}
              aria-describedby={errors.employmentStatus ? 'employmentStatus-error' : undefined}
            >
              <option value="">Select status</option>
              <option value="ACTIVE">Active</option>
              <option value="INACTIVE">Inactive</option>
              <option value="ON_LEAVE">On Leave</option>
            </select>
            {errors.employmentStatus && (
              <span id="employmentStatus-error" style={styles.errorText} role="alert">
                {errors.employmentStatus}
              </span>
            )}
          </div>

          <div style={styles.buttonGroup}>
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
              {isLoading ? 'Updating...' : 'Update Staff'}
            </button>
          </div>
        </form>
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
    boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
    width: '100%',
    maxWidth: '500px',
    maxHeight: '90vh',
    overflowY: 'auto' as const
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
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
    fontSize: '1.5rem',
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
  form: {
    padding: '1.5rem'
  },
  errorBanner: {
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    padding: '0.75rem 1rem',
    borderRadius: '6px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  formGroup: {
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
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    boxSizing: 'border-box' as const,
    transition: 'border-color 0.15s'
  },
  select: {
    width: '100%',
    padding: '0.5rem 0.75rem',
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
    backgroundColor: 'white',
    cursor: 'pointer',
    boxSizing: 'border-box' as const,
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
  buttonGroup: {
    display: 'flex',
    gap: '0.75rem',
    justifyContent: 'flex-end',
    marginTop: '1.5rem'
  },
  cancelButton: {
    padding: '0.5rem 1rem',
    fontSize: '0.875rem',
    fontWeight: '500',
    color: '#374151',
    backgroundColor: 'white',
    border: '1px solid #d1d5db',
    borderRadius: '6px',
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
    borderRadius: '6px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  }
}

export default StaffEditForm