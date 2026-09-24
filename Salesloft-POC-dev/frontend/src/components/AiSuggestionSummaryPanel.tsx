import type { RosterGenerationResponse } from '../types/rosterGeneration.types'

interface AiSuggestionSummaryPanelProps {
  response: RosterGenerationResponse
}

export default function AiSuggestionSummaryPanel({ response }: AiSuggestionSummaryPanelProps) {
  // The backend reports the assignments it produced rather than a precomputed count.
  const totalShiftsGenerated = response.generatedAssignments?.length ?? 0
  const optimizationNotes = response.optimizationNotes ?? []
  const rationaleSummary = [response.rationaleAgent1, response.rationaleAgent2]
    .filter(Boolean)
    .join(' ')

  return (
    <div style={styles.panel} role="region" aria-labelledby="ai-summary-heading">
      <h3 id="ai-summary-heading" style={styles.heading}>
        AI Generation Summary
      </h3>

      <div style={styles.content}>
        <div style={styles.statItem}>
          <span style={styles.statLabel}>Total Shifts Generated:</span>
          <span style={styles.statValue}>{totalShiftsGenerated}</span>
        </div>

        {optimizationNotes.length > 0 && (
          <div style={styles.noteSection}>
            <h4 style={styles.noteHeading}>Optimization Notes</h4>
            <ul style={styles.noteList}>
              {optimizationNotes.map((note, index) => (
                <li key={index} style={styles.noteText}>{note}</li>
              ))}
            </ul>
          </div>
        )}

        {rationaleSummary && (
          <div style={styles.noteSection}>
            <h4 style={styles.noteHeading}>Rationale Summary</h4>
            <p style={styles.noteText}>{rationaleSummary}</p>
          </div>
        )}
      </div>
    </div>
  )
}

const styles = {
  panel: {
    backgroundColor: '#eff6ff',
    border: '1px solid #bfdbfe',
    borderRadius: '8px',
    padding: '1.5rem',
    marginBottom: '1.5rem'
  },
  heading: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: '#1e40af',
    marginBottom: '1rem'
  },
  content: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem'
  },
  statItem: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem'
  },
  statLabel: {
    fontSize: '0.875rem',
    fontWeight: 500,
    color: '#374151'
  },
  statValue: {
    fontSize: '1.25rem',
    fontWeight: 700,
    color: '#1e40af'
  },
  noteSection: {
    marginTop: '0.5rem'
  },
  noteHeading: {
    fontSize: '0.875rem',
    fontWeight: 600,
    color: '#374151',
    marginBottom: '0.5rem'
  },
  noteList: {
    margin: 0,
    paddingLeft: '1.25rem',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem'
  },
  noteText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    lineHeight: '1.5'
  }
}