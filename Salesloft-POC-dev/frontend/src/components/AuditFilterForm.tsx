import { useState, useEffect, FormEvent, ChangeEvent } from 'react'
import { AuditFilters } from '../types/audit.types'
import { listRosters, RosterSummary } from '../api/rosterApi'

interface AuditFilterFormProps {
  onSubmit: (filters: AuditFilters) => void
  onReset: () => void
  initialFilters: AuditFilters
}

const ENTITY_TYPES = [
  { value: '', label: '— All Entity Types —' },
  { value: 'ROSTER', label: 'Roster' },
  { value: 'SHIFT', label: 'Shift' },
  { value: 'STAFF', label: 'Staff' },
  { value: 'USER', label: 'User' },
]

const ACTION_TYPES = [
  { value: '', label: '— All Actions —' },
  { value: 'CREATE', label: 'CREATE' },
  { value: 'UPDATE', label: 'UPDATE' },
  { value: 'DELETE', label: 'DELETE' },
  { value: 'PUBLISH', label: 'PUBLISH' },
  { value: 'GENERATE', label: 'GENERATE' },
]

function formatRosterLabel(r: RosterSummary): string {
  const fmt = (d: string) => {
    const parts = d.split('-')
    if (parts.length === 3) {
      const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']
      return `${months[parseInt(parts[1]) - 1]} ${parseInt(parts[2])}`
    }
    return d
  }
  // Compute week end (start + 6 days)
  const startParts = r.weekStartDate.split('-').map(Number)
  const endDate = new Date(startParts[0], startParts[1] - 1, startParts[2] + 6)
  const endStr = `${endDate.getFullYear()}-${String(endDate.getMonth()+1).padStart(2,'0')}-${String(endDate.getDate()).padStart(2,'0')}`
  const shiftInfo = r.shiftCount !== undefined ? ` • ${r.shiftCount} shifts` : ''
  return `Roster #${r.rosterId} — Week ${fmt(r.weekStartDate)} → ${fmt(endStr)} (${r.status}${shiftInfo})`
}

function AuditFilterForm({ onSubmit, onReset, initialFilters }: AuditFilterFormProps) {
  const [entityType, setEntityType] = useState(initialFilters.entityType || '')
  const [entityId, setEntityId] = useState(initialFilters.entityId || '')
  const [startDate, setStartDate] = useState(initialFilters.startDate || '')
  const [endDate, setEndDate] = useState(initialFilters.endDate || '')
  const [actorId, setActorId] = useState(initialFilters.actorId || '')
  const [action, setAction] = useState(initialFilters.action || '')
  const [validationError, setValidationError] = useState<string | null>(null)
  const [rosters, setRosters] = useState<RosterSummary[]>([])
  const [loadingRosters, setLoadingRosters] = useState(false)

  useEffect(() => {
    if (entityType.toUpperCase() === 'ROSTER') {
      setLoadingRosters(true)
      listRosters()
        .then(data => setRosters(data))
        .catch(() => setRosters([]))
        .finally(() => setLoadingRosters(false))
    }
  }, [entityType])

  function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setValidationError(null)

    if (startDate && endDate) {
      const start = new Date(startDate)
      const end = new Date(endDate)
      if (isNaN(start.getTime()) || isNaN(end.getTime())) {
        setValidationError('Invalid date format. Please use a valid date.')
        return
      }
      if (end < start) {
        setValidationError('End date must be after start date.')
        return
      }
    }

    const filters: AuditFilters = {}
    if (entityType.trim()) filters.entityType = entityType.trim()
    if (entityId.trim()) filters.entityId = entityId.trim()
    if (startDate) filters.startDate = new Date(startDate).toISOString()
    if (endDate) filters.endDate = new Date(endDate).toISOString()
    if (actorId.trim()) filters.actorId = actorId.trim()
    if (action.trim()) filters.action = action.trim()

    onSubmit(filters)
  }

  function handleReset() {
    setEntityType('')
    setEntityId('')
    setStartDate('')
    setEndDate('')
    setActorId('')
    setAction('')
    setValidationError(null)
    setRosters([])
    onReset()
  }

  const isRosterType = entityType.toUpperCase() === 'ROSTER'

  return (
    <form onSubmit={handleSubmit} style={styles.form}>
      <div style={styles.formHeader}>
        <h2 style={styles.formTitle}>Filter Audit Entries</h2>
      </div>

      {validationError && (
        <div style={styles.validationError} role="alert">
          {validationError}
        </div>
      )}

      <div style={styles.formGrid}>
        {/* Entity Type dropdown */}
        <div style={styles.formGroup}>
          <label htmlFor="entityType" style={styles.label}>Entity Type</label>
          <select
            id="entityType"
            value={entityType}
            onChange={(e: ChangeEvent<HTMLSelectElement>) => {
              setEntityType(e.target.value)
              setEntityId('')
              setValidationError(null)
            }}
            style={styles.select}
          >
            {ENTITY_TYPES.map(opt => (
              <option key={opt.value} value={opt.value}>{opt.label}</option>
            ))}
          </select>
          <span style={styles.hint}>Filter by the type of entity that was modified</span>
        </div>

        {/* Entity ID — roster dropdown when ROSTER selected, else plain text */}
        <div style={styles.formGroup}>
          <label htmlFor="entityId" style={styles.label}>
            {isRosterType ? 'Roster' : 'Entity ID'}
          </label>
          {isRosterType ? (
            loadingRosters ? (
              <div style={styles.loadingText}>Loading rosters…</div>
            ) : (
              <select
                id="entityId"
                value={entityId}
                onChange={(e: ChangeEvent<HTMLSelectElement>) => setEntityId(e.target.value)}
                style={styles.select}
              >
                <option value="">— All Rosters —</option>
                {rosters.map(r => (
                  <option key={r.rosterId} value={String(r.rosterId)}>
                    {formatRosterLabel(r)}
                  </option>
                ))}
              </select>
            )
          ) : (
            <input
              type="text"
              id="entityId"
              value={entityId}
              onChange={(e: ChangeEvent<HTMLInputElement>) => {
                setEntityId(e.target.value)
                setValidationError(null)
              }}
              style={styles.input}
              placeholder="e.g., 12345"
              aria-describedby="entityId-hint"
            />
          )}
          <span id="entityId-hint" style={styles.hint}>
            {isRosterType
              ? 'Select the roster to filter audit events for'
              : 'Filter by the specific entity identifier'}
          </span>
        </div>

        {/* Start Date */}
        <div style={styles.formGroup}>
          <label htmlFor="startDate" style={styles.label}>Start Date</label>
          <input
            type="datetime-local"
            id="startDate"
            value={startDate}
            onChange={(e: ChangeEvent<HTMLInputElement>) => {
              setStartDate(e.target.value)
              setValidationError(null)
            }}
            style={styles.input}
            aria-describedby="startDate-hint"
          />
          <span id="startDate-hint" style={styles.hint}>Filter events from this date onwards</span>
        </div>

        {/* End Date */}
        <div style={styles.formGroup}>
          <label htmlFor="endDate" style={styles.label}>End Date</label>
          <input
            type="datetime-local"
            id="endDate"
            value={endDate}
            onChange={(e: ChangeEvent<HTMLInputElement>) => {
              setEndDate(e.target.value)
              setValidationError(null)
            }}
            style={styles.input}
            aria-describedby="endDate-hint"
          />
          <span id="endDate-hint" style={styles.hint}>Filter events up to this date</span>
        </div>

        {/* Actor / User */}
        <div style={styles.formGroup}>
          <label htmlFor="actorId" style={styles.label}>Actor / User</label>
          <input
            type="text"
            id="actorId"
            value={actorId}
            onChange={(e: ChangeEvent<HTMLInputElement>) => {
              setActorId(e.target.value)
              setValidationError(null)
            }}
            style={styles.input}
            placeholder="e.g., manager1"
            aria-describedby="actorId-hint"
          />
          <span id="actorId-hint" style={styles.hint}>Filter by the user who performed the action</span>
        </div>

        {/* Action Type dropdown */}
        <div style={styles.formGroup}>
          <label htmlFor="action" style={styles.label}>Action Type</label>
          <select
            id="action"
            value={action}
            onChange={(e: ChangeEvent<HTMLSelectElement>) => {
              setAction(e.target.value)
              setValidationError(null)
            }}
            style={styles.select}
          >
            {ACTION_TYPES.map(opt => (
              <option key={opt.value} value={opt.value}>{opt.label}</option>
            ))}
          </select>
          <span style={styles.hint}>Filter by the type of action performed</span>
        </div>
      </div>

      <div style={styles.formActions}>
        <button type="button" onClick={handleReset} style={styles.resetButton} aria-label="Reset all filters">
          Reset Filters
        </button>
        <button type="submit" style={styles.submitButton} aria-label="Apply filters">
          Apply Filters
        </button>
      </div>
    </form>
  )
}

const styles = {
  form: { width: '100%' },
  formHeader: { marginBottom: '1.5rem' },
  formTitle: { fontSize: '1.25rem', fontWeight: 600, color: '#1a1a1a', margin: 0 },
  validationError: {
    padding: '0.75rem 1rem',
    backgroundColor: '#ffebee',
    color: '#c62828',
    borderRadius: '4px',
    marginBottom: '1.5rem',
    fontSize: '0.875rem'
  },
  formGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))',
    gap: '1.5rem',
    marginBottom: '1.5rem'
  },
  formGroup: { display: 'flex', flexDirection: 'column' as const },
  label: { fontSize: '0.875rem', fontWeight: 500, color: '#424242', marginBottom: '0.5rem' },
  input: {
    padding: '0.75rem',
    fontSize: '1rem',
    border: '1px solid #d0d0d0',
    borderRadius: '4px',
    transition: 'border-color 0.2s',
    outline: 'none'
  },
  select: {
    padding: '0.75rem',
    fontSize: '1rem',
    border: '1px solid #d0d0d0',
    borderRadius: '4px',
    backgroundColor: 'white',
    cursor: 'pointer',
    outline: 'none'
  },
  hint: { fontSize: '0.75rem', color: '#757575', marginTop: '0.25rem' },
  loadingText: { fontSize: '0.875rem', color: '#888', padding: '0.75rem 0' },
  formActions: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '1rem',
    paddingTop: '1rem',
    borderTop: '1px solid #e0e0e0'
  },
  resetButton: {
    padding: '0.75rem 1.5rem',
    fontSize: '1rem',
    fontWeight: 500,
    color: '#616161',
    backgroundColor: 'white',
    border: '1px solid #d0d0d0',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'all 0.2s'
  },
  submitButton: {
    padding: '0.75rem 1.5rem',
    fontSize: '1rem',
    fontWeight: 500,
    color: 'white',
    backgroundColor: '#1976d2',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    transition: 'background-color 0.2s'
  }
}

export default AuditFilterForm