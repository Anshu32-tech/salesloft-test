import { useState, FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { signup } from '../api/authApi'
import type { SignupRequest } from '../types/auth.types'

interface SignupFormData {
  username: string
  password: string
  confirmPassword: string
  role: 'FACILITY_MANAGER' | 'GROUND_STAFF'
  facilityId: string
  facilityName: string
  staffId: string
}

type FormErrors = Partial<Record<keyof SignupFormData, string>>

const VALIDATION_MESSAGES = {
  usernameMissing: 'Username is required',
  usernameTooShort: 'Username must be at least 3 characters',
  pwdMissing: 'Required',
  pwdTooShort: 'Must be at least 8 characters',
  pwdMismatch: 'Entries do not match',
  facilityIdMissing: 'Facility ID is required',
  facilityIdInvalid: 'Facility ID must be a number',
  facilityNameMissing: 'Facility name is required',
  staffIdInvalid: 'Staff ID must be a number'
}

const initialFormData: SignupFormData = {
  username: '',
  password: '',
  confirmPassword: '',
  role: 'GROUND_STAFF',
  facilityId: '',
  facilityName: '',
  staffId: ''
}

function SignupPage() {
  const navigate = useNavigate()
  const { setAuthState } = useAuth()

  const [formData, setFormData] = useState<SignupFormData>(initialFormData)
  const [errors, setErrors] = useState<FormErrors>({})
  const [isLoading, setIsLoading] = useState(false)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const validateForm = (): boolean => {
    const newErrors: FormErrors = {}

    if (!formData.username.trim()) {
      newErrors.username = VALIDATION_MESSAGES.usernameMissing
    } else if (formData.username.trim().length < 3) {
      newErrors.username = VALIDATION_MESSAGES.usernameTooShort
    }

    if (!formData.password) {
      newErrors.password = VALIDATION_MESSAGES.pwdMissing
    } else if (formData.password.length < 8) {
      newErrors.password = VALIDATION_MESSAGES.pwdTooShort
    }

    if (formData.confirmPassword !== formData.password) {
      newErrors.confirmPassword = VALIDATION_MESSAGES.pwdMismatch
    }

    if (!formData.facilityId.trim()) {
      newErrors.facilityId = VALIDATION_MESSAGES.facilityIdMissing
    } else if (!/^\d+$/.test(formData.facilityId.trim())) {
      newErrors.facilityId = VALIDATION_MESSAGES.facilityIdInvalid
    }

    if (formData.staffId.trim() && !/^\d+$/.test(formData.staffId.trim())) {
      newErrors.staffId = VALIDATION_MESSAGES.staffIdInvalid
    }

    if (!formData.facilityName.trim()) {
      newErrors.facilityName = VALIDATION_MESSAGES.facilityNameMissing
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setErrorMessage(null)

    if (!validateForm()) {
      return
    }

    setIsLoading(true)

    try {
      const request: SignupRequest = {
        username: formData.username.trim(),
        password: formData.password,
        role: formData.role,
        facilityId: Number(formData.facilityId.trim()),
        facilityName: formData.facilityName.trim(),
        ...(formData.staffId.trim() ? { staffId: Number(formData.staffId.trim()) } : {})
      }

      const response = await signup(request)
      setAuthState(response)

      const destination = response.role === 'FACILITY_MANAGER' ? '/dashboard' : '/my-schedule'
      navigate(destination, { replace: true })
    } catch (error: unknown) {
      const message = error instanceof Error ? error.message : 'Signup failed. Please try again.'
      setErrorMessage(message)
    } finally {
      setIsLoading(false)
    }
  }

  const handleInputChange = (field: keyof SignupFormData, value: string) => {
    setFormData(prev => ({ ...prev, [field]: value }))
    if (errors[field]) {
      setErrors(prev => ({ ...prev, [field]: undefined }))
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <h1 style={styles.title}>Create Account</h1>
        <p style={styles.subtitle}>Visitor Information System</p>

        {errorMessage && (
          <div style={styles.errorAlert} role="alert" aria-live="polite">
            {errorMessage}
          </div>
        )}

        <form onSubmit={handleSubmit} noValidate>
          <div style={styles.formGroup}>
            <label htmlFor="username" style={styles.label}>
              Username
            </label>
            <input
              id="username"
              type="text"
              value={formData.username}
              onChange={(e) => handleInputChange('username', e.target.value)}
              disabled={isLoading}
              aria-invalid={!!errors.username}
              aria-describedby={errors.username ? 'username-error' : undefined}
              style={{
                ...styles.input,
                ...(errors.username ? styles.inputError : {})
              }}
              autoComplete="username"
            />
            {errors.username && (
              <span id="username-error" style={styles.errorText} role="alert">
                {errors.username}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="password" style={styles.label}>
              Password
            </label>
            <input
              id="password"
              type="password"
              value={formData.password}
              onChange={(e) => handleInputChange('password', e.target.value)}
              disabled={isLoading}
              aria-invalid={!!errors.password}
              aria-describedby={errors.password ? 'password-error' : undefined}
              style={{
                ...styles.input,
                ...(errors.password ? styles.inputError : {})
              }}
              autoComplete="new-password"
            />
            {errors.password && (
              <span id="password-error" style={styles.errorText} role="alert">
                {errors.password}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="confirmPassword" style={styles.label}>
              Confirm Password
            </label>
            <input
              id="confirmPassword"
              type="password"
              value={formData.confirmPassword}
              onChange={(e) => handleInputChange('confirmPassword', e.target.value)}
              disabled={isLoading}
              aria-invalid={!!errors.confirmPassword}
              aria-describedby={errors.confirmPassword ? 'confirmPassword-error' : undefined}
              style={{
                ...styles.input,
                ...(errors.confirmPassword ? styles.inputError : {})
              }}
              autoComplete="new-password"
            />
            {errors.confirmPassword && (
              <span id="confirmPassword-error" style={styles.errorText} role="alert">
                {errors.confirmPassword}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="role" style={styles.label}>
              Role
            </label>
            <select
              id="role"
              value={formData.role}
              onChange={(e) => handleInputChange('role', e.target.value)}
              disabled={isLoading}
              style={styles.input}
            >
              <option value="GROUND_STAFF">Ground Staff</option>
              <option value="FACILITY_MANAGER">Facility Manager</option>
            </select>
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="facilityId" style={styles.label}>
              Facility ID
            </label>
            <input
              id="facilityId"
              type="text"
              inputMode="numeric"
              value={formData.facilityId}
              onChange={(e) => handleInputChange('facilityId', e.target.value)}
              disabled={isLoading}
              aria-invalid={!!errors.facilityId}
              aria-describedby={errors.facilityId ? 'facilityId-error' : undefined}
              style={{
                ...styles.input,
                ...(errors.facilityId ? styles.inputError : {})
              }}
            />
            {errors.facilityId && (
              <span id="facilityId-error" style={styles.errorText} role="alert">
                {errors.facilityId}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="facilityName" style={styles.label}>
              Facility Name
            </label>
            <input
              id="facilityName"
              type="text"
              value={formData.facilityName}
              onChange={(e) => handleInputChange('facilityName', e.target.value)}
              disabled={isLoading}
              aria-invalid={!!errors.facilityName}
              aria-describedby={errors.facilityName ? 'facilityName-error' : undefined}
              style={{
                ...styles.input,
                ...(errors.facilityName ? styles.inputError : {})
              }}
            />
            {errors.facilityName && (
              <span id="facilityName-error" style={styles.errorText} role="alert">
                {errors.facilityName}
              </span>
            )}
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="staffId" style={styles.label}>
              Staff ID (optional)
            </label>
            <input
              id="staffId"
              type="text"
              value={formData.staffId}
              onChange={(e) => handleInputChange('staffId', e.target.value)}
              disabled={isLoading}
              aria-invalid={!!errors.staffId}
              aria-describedby={errors.staffId ? 'staffId-error' : 'staffId-hint'}
              style={{
                ...styles.input,
                ...(errors.staffId ? styles.inputError : {})
              }}
            />
            {errors.staffId ? (
              <span id="staffId-error" style={styles.errorText} role="alert">
                {errors.staffId}
              </span>
            ) : (
              <span id="staffId-hint" style={styles.hintText}>
                If your manager already added you as a staff member, enter the staff ID they
                gave you so your schedule is linked to this account.
              </span>
            )}
          </div>

          <button
            type="submit"
            disabled={isLoading}
            style={{
              ...styles.button,
              ...(isLoading ? styles.buttonDisabled : {})
            }}
            aria-busy={isLoading}
          >
            {isLoading ? 'Creating account...' : 'Sign Up'}
          </button>
        </form>

        <p style={styles.footerText}>
          Already have an account? <Link to="/login" style={styles.link}>Sign in</Link>
        </p>
      </div>
    </div>
  )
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
  card: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
    width: '100%',
    maxWidth: '400px'
  },
  title: {
    fontSize: '1.875rem',
    fontWeight: 'bold',
    marginBottom: '0.5rem',
    textAlign: 'center' as const,
    color: '#1f2937'
  },
  subtitle: {
    fontSize: '0.875rem',
    color: '#6b7280',
    textAlign: 'center' as const,
    marginBottom: '2rem'
  },
  errorAlert: {
    backgroundColor: '#fee2e2',
    border: '1px solid #fca5a5',
    color: '#991b1b',
    padding: '0.75rem',
    borderRadius: '4px',
    marginBottom: '1rem',
    fontSize: '0.875rem'
  },
  formGroup: {
    marginBottom: '1.5rem'
  },
  label: {
    display: 'block',
    fontSize: '0.875rem',
    fontWeight: '500',
    marginBottom: '0.5rem',
    color: '#374151'
  },
  input: {
    width: '100%',
    padding: '0.625rem',
    fontSize: '1rem',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    outline: 'none',
    transition: 'border-color 0.15s',
    boxSizing: 'border-box' as const
  },
  inputError: {
    borderColor: '#ef4444'
  },
  errorText: {
    display: 'block',
    fontSize: '0.75rem',
    color: '#ef4444',
    marginTop: '0.25rem'
  },
  hintText: {
    display: 'block',
    fontSize: '0.75rem',
    color: '#6b7280',
    marginTop: '0.25rem'
  },
  button: {
    width: '100%',
    padding: '0.75rem',
    fontSize: '1rem',
    fontWeight: '500',
    color: 'white',
    backgroundColor: '#2563eb',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.15s'
  },
  buttonDisabled: {
    backgroundColor: '#93c5fd',
    cursor: 'not-allowed'
  },
  footerText: {
    marginTop: '1.5rem',
    fontSize: '0.875rem',
    color: '#6b7280',
    textAlign: 'center' as const
  },
  link: {
    color: '#2563eb',
    fontWeight: '500',
    textDecoration: 'none'
  }
}

export default SignupPage
