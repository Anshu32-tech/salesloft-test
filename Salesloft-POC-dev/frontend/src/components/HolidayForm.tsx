import { useState, FormEvent } from 'react';
import type { HolidayCreateRequest, HolidayUpdateRequest, HolidayResponse } from '../types/holiday.types';

interface HolidayFormProps {
  initialData?: HolidayResponse;
  onSubmit: (data: HolidayCreateRequest | HolidayUpdateRequest) => Promise<void>;
  onCancel: () => void;
  submitLabel?: string;
}

function HolidayForm({ initialData, onSubmit, onCancel, submitLabel = 'Save' }: HolidayFormProps) {
  const [formData, setFormData] = useState({
    name: initialData?.name || '',
    effective_from: initialData?.effective_from || '',
    effective_to: initialData?.effective_to || '',
    region: initialData?.region || '',
    facility_id: initialData?.facility_id?.toString() || '',
  });

  const [errors, setErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);

  const validateForm = (): boolean => {
    const newErrors: Record<string, string> = {};

    if (!formData.name.trim()) {
      newErrors.name = 'Name is required';
    }

    if (!formData.effective_from) {
      newErrors.effective_from = 'Effective from date is required';
    }

    if (formData.effective_to && formData.effective_from) {
      const effectiveFrom = new Date(formData.effective_from);
      const effectiveTo = new Date(formData.effective_to);
      if (effectiveTo < effectiveFrom) {
        newErrors.effective_to = 'Effective to date must be on or after effective from date';
      }
    }

    if (!formData.region.trim()) {
      newErrors.region = 'Region is required';
    }

    if (!formData.facility_id) {
      newErrors.facility_id = 'Facility ID is required';
    } else if (isNaN(Number(formData.facility_id))) {
      newErrors.facility_id = 'Facility ID must be a number';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    setSubmitting(true);
    try {
      const submitData = {
        name: formData.name.trim(),
        date: formData.effective_from,
        effective_from: formData.effective_from,
        effective_to: formData.effective_to || undefined,
        region: formData.region.trim(),
        facility_id: Number(formData.facility_id),
      };
      await onSubmit(submitData);
    } catch (error) {
      setErrors({ submit: error instanceof Error ? error.message : 'Failed to save holiday' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleChange = (field: string, value: string) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
    if (errors[field]) {
      setErrors((prev) => {
        const newErrors = { ...prev };
        delete newErrors[field];
        return newErrors;
      });
    }
  };

  return (
    <form onSubmit={handleSubmit} style={styles.form} aria-label="Holiday form">
      <div style={styles.formGroup}>
        <label htmlFor="name" style={styles.label}>
          Name <span style={styles.required} aria-label="required">*</span>
        </label>
        <input
          id="name"
          type="text"
          value={formData.name}
          onChange={(e) => handleChange('name', e.target.value)}
          style={errors.name ? { ...styles.input, ...styles.inputError } : styles.input}
          aria-invalid={!!errors.name}
          aria-describedby={errors.name ? 'name-error' : undefined}
        />
        {errors.name && (
          <span id="name-error" style={styles.errorText} role="alert">
            ⚠ {errors.name}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="effective_from" style={styles.label}>
          Effective From <span style={styles.required} aria-label="required">*</span>
        </label>
        <input
          id="effective_from"
          type="date"
          value={formData.effective_from}
          onChange={(e) => handleChange('effective_from', e.target.value)}
          style={errors.effective_from ? { ...styles.input, ...styles.inputError } : styles.input}
          aria-invalid={!!errors.effective_from}
          aria-describedby={errors.effective_from ? 'effective_from-error' : undefined}
        />
        {errors.effective_from && (
          <span id="effective_from-error" style={styles.errorText} role="alert">
            ⚠ {errors.effective_from}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="effective_to" style={styles.label}>
          Effective To
        </label>
        <input
          id="effective_to"
          type="date"
          value={formData.effective_to}
          onChange={(e) => handleChange('effective_to', e.target.value)}
          style={errors.effective_to ? { ...styles.input, ...styles.inputError } : styles.input}
          aria-invalid={!!errors.effective_to}
          aria-describedby={errors.effective_to ? 'effective_to-error' : undefined}
        />
        {errors.effective_to && (
          <span id="effective_to-error" style={styles.errorText} role="alert">
            ⚠ {errors.effective_to}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="region" style={styles.label}>
          Region <span style={styles.required} aria-label="required">*</span>
        </label>
        <input
          id="region"
          type="text"
          value={formData.region}
          onChange={(e) => handleChange('region', e.target.value)}
          style={errors.region ? { ...styles.input, ...styles.inputError } : styles.input}
          aria-invalid={!!errors.region}
          aria-describedby={errors.region ? 'region-error' : undefined}
        />
        {errors.region && (
          <span id="region-error" style={styles.errorText} role="alert">
            ⚠ {errors.region}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="facility_id" style={styles.label}>
          Facility ID <span style={styles.required} aria-label="required">*</span>
        </label>
        <input
          id="facility_id"
          type="number"
          value={formData.facility_id}
          onChange={(e) => handleChange('facility_id', e.target.value)}
          style={errors.facility_id ? { ...styles.input, ...styles.inputError } : styles.input}
          aria-invalid={!!errors.facility_id}
          aria-describedby={errors.facility_id ? 'facility_id-error' : undefined}
        />
        {errors.facility_id && (
          <span id="facility_id-error" style={styles.errorText} role="alert">
            ⚠ {errors.facility_id}
          </span>
        )}
      </div>

      {errors.submit && (
        <div style={styles.submitError} role="alert">
          ⚠ {errors.submit}
        </div>
      )}

      <div style={styles.buttonGroup}>
        <button
          type="button"
          onClick={onCancel}
          style={styles.cancelButton}
          disabled={submitting}
        >
          Cancel
        </button>
        <button
          type="submit"
          style={styles.submitButton}
          disabled={submitting}
          aria-busy={submitting}
        >
          {submitting ? 'Saving...' : submitLabel}
        </button>
      </div>
    </form>
  );
}

const styles = {
  form: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem',
  },
  formGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem',
  },
  label: {
    fontSize: '14px',
    fontWeight: 500,
    color: '#374151',
  },
  required: {
    color: '#ef4444',
  },
  input: {
    padding: '8px 12px',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    fontSize: '14px',
    outline: 'none',
  },
  inputError: {
    borderColor: '#ef4444',
  },
  errorText: {
    fontSize: '12px',
    color: '#ef4444',
    display: 'flex',
    alignItems: 'center',
    gap: '4px',
  },
  submitError: {
    padding: '12px',
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    borderRadius: '4px',
    fontSize: '14px',
  },
  buttonGroup: {
    display: 'flex',
    gap: '1rem',
    justifyContent: 'flex-end',
    marginTop: '1rem',
  },
  cancelButton: {
    padding: '8px 16px',
    backgroundColor: '#f3f4f6',
    color: '#374151',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
  submitButton: {
    padding: '8px 16px',
    backgroundColor: '#3b82f6',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
};

export default HolidayForm;