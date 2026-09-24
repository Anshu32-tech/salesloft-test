import { useState, useEffect } from 'react';
import {
  LaborLawRuleCreateRequest,
  LaborLawRuleUpdateRequest,
  LaborLawRuleResponse,
} from '../types/laborLawRule.types';

interface LaborLawRuleFormProps {
  rule?: LaborLawRuleResponse;
  onSubmit: (data: LaborLawRuleCreateRequest | LaborLawRuleUpdateRequest) => Promise<void>;
  onCancel: () => void;
  isLoading?: boolean;
}

function LaborLawRuleForm({ rule, onSubmit, onCancel, isLoading = false }: LaborLawRuleFormProps) {
  const [formData, setFormData] = useState<LaborLawRuleCreateRequest>({
    facilityId: rule?.facilityId || 0,
    region: rule?.region || '',
    effectiveDate: rule?.effectiveDate || '',
    ruleType: rule?.ruleType || '',
    ruleValue: rule?.ruleValue || '',
    description: rule?.description || '',
  });

  const [errors, setErrors] = useState<Record<string, string>>({});

  useEffect(() => {
    if (rule) {
      setFormData({
        facilityId: rule.facilityId,
        region: rule.region,
        effectiveDate: rule.effectiveDate,
        ruleType: rule.ruleType,
        ruleValue: rule.ruleValue,
        description: rule.description || '',
      });
    }
  }, [rule]);

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {};

    if (!formData.facilityId || formData.facilityId <= 0) {
      newErrors.facilityId = 'Facility ID is required and must be positive';
    }
    if (!formData.region.trim()) {
      newErrors.region = 'Region is required';
    }
    if (!formData.effectiveDate) {
      newErrors.effectiveDate = 'Effective date is required';
    }
    if (!formData.ruleType.trim()) {
      newErrors.ruleType = 'Rule type is required';
    }
    if (!formData.ruleValue.trim()) {
      newErrors.ruleValue = 'Rule value is required';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validate()) {
      return;
    }

    try {
      await onSubmit(formData);
    } catch (error) {
      console.error('Form submission error:', error);
    }
  };

  const handleChange = (field: keyof LaborLawRuleCreateRequest, value: string | number) => {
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
    <form onSubmit={handleSubmit} style={styles.form}>
      <div style={styles.formGroup}>
        <label htmlFor="facilityId" style={styles.label}>
          Facility ID <span style={styles.required}>*</span>
        </label>
        <input
          id="facilityId"
          type="number"
          value={formData.facilityId || ''}
          onChange={(e) => handleChange('facilityId', parseInt(e.target.value) || 0)}
          style={errors.facilityId ? { ...styles.input, ...styles.inputError } : styles.input}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!errors.facilityId}
          aria-describedby={errors.facilityId ? 'facilityId-error' : undefined}
        />
        {errors.facilityId && (
          <span id="facilityId-error" style={styles.errorText} role="alert">
            {errors.facilityId}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="region" style={styles.label}>
          Region <span style={styles.required}>*</span>
        </label>
        <input
          id="region"
          type="text"
          value={formData.region}
          onChange={(e) => handleChange('region', e.target.value)}
          style={errors.region ? { ...styles.input, ...styles.inputError } : styles.input}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!errors.region}
          aria-describedby={errors.region ? 'region-error' : undefined}
        />
        {errors.region && (
          <span id="region-error" style={styles.errorText} role="alert">
            {errors.region}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="effectiveDate" style={styles.label}>
          Effective Date <span style={styles.required}>*</span>
        </label>
        <input
          id="effectiveDate"
          type="date"
          value={formData.effectiveDate}
          onChange={(e) => handleChange('effectiveDate', e.target.value)}
          style={errors.effectiveDate ? { ...styles.input, ...styles.inputError } : styles.input}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!errors.effectiveDate}
          aria-describedby={errors.effectiveDate ? 'effectiveDate-error' : undefined}
        />
        {errors.effectiveDate && (
          <span id="effectiveDate-error" style={styles.errorText} role="alert">
            {errors.effectiveDate}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="ruleType" style={styles.label}>
          Rule Type <span style={styles.required}>*</span>
        </label>
        <input
          id="ruleType"
          type="text"
          value={formData.ruleType}
          onChange={(e) => handleChange('ruleType', e.target.value)}
          placeholder="e.g., MAX_WEEKLY_HOURS, MANDATORY_BREAKS"
          style={errors.ruleType ? { ...styles.input, ...styles.inputError } : styles.input}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!errors.ruleType}
          aria-describedby={errors.ruleType ? 'ruleType-error' : undefined}
        />
        {errors.ruleType && (
          <span id="ruleType-error" style={styles.errorText} role="alert">
            {errors.ruleType}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="ruleValue" style={styles.label}>
          Rule Value <span style={styles.required}>*</span>
        </label>
        <textarea
          id="ruleValue"
          value={formData.ruleValue}
          onChange={(e) => handleChange('ruleValue', e.target.value)}
          placeholder="Enter rule value (JSON or structured text)"
          rows={4}
          style={errors.ruleValue ? { ...styles.textarea, ...styles.inputError } : styles.textarea}
          disabled={isLoading}
          aria-required="true"
          aria-invalid={!!errors.ruleValue}
          aria-describedby={errors.ruleValue ? 'ruleValue-error' : undefined}
        />
        {errors.ruleValue && (
          <span id="ruleValue-error" style={styles.errorText} role="alert">
            {errors.ruleValue}
          </span>
        )}
      </div>

      <div style={styles.formGroup}>
        <label htmlFor="description" style={styles.label}>
          Description
        </label>
        <textarea
          id="description"
          value={formData.description}
          onChange={(e) => handleChange('description', e.target.value)}
          placeholder="Optional description"
          rows={3}
          style={styles.textarea}
          disabled={isLoading}
        />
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
          {isLoading ? 'Saving...' : rule ? 'Update Rule' : 'Create Rule'}
        </button>
      </div>
    </form>
  );
}

const styles = {
  form: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.5rem',
  },
  formGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem',
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#374151',
  },
  required: {
    color: '#DC2626',
  },
  input: {
    padding: '0.5rem 0.75rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    fontSize: '0.875rem',
    outline: 'none',
  },
  textarea: {
    padding: '0.5rem 0.75rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    fontSize: '0.875rem',
    outline: 'none',
    fontFamily: 'inherit',
    resize: 'vertical' as const,
  },
  inputError: {
    borderColor: '#DC2626',
  },
  errorText: {
    fontSize: '0.75rem',
    color: '#DC2626',
  },
  buttonGroup: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.75rem',
    marginTop: '1rem',
  },
  cancelButton: {
    padding: '0.5rem 1rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    backgroundColor: 'white',
    color: '#374151',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
  submitButton: {
    padding: '0.5rem 1rem',
    border: 'none',
    borderRadius: '0.375rem',
    backgroundColor: '#2563EB',
    color: 'white',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
};

export default LaborLawRuleForm;