interface RosterToolbarProps {
  onSaveDraft: () => void
  onPublish: () => void
  isSaving: boolean
  isPublishing: boolean
  canPublish: boolean
  publishDisabledReason?: string
}

export default function RosterToolbar({
  onSaveDraft,
  onPublish,
  isSaving,
  isPublishing,
  canPublish,
  publishDisabledReason
}: RosterToolbarProps) {
  return (
    <div style={styles.toolbar}>
      <button
        onClick={onSaveDraft}
        disabled={isSaving}
        style={{
          ...styles.button,
          ...styles.saveDraftButton,
          ...(isSaving ? styles.buttonDisabled : {})
        }}
        aria-label="Save draft roster"
        aria-busy={isSaving}
      >
        {isSaving ? (
          <>
            <span style={styles.spinner} aria-hidden="true">⟳</span>
            Saving...
          </>
        ) : (
          'Save Draft'
        )}
      </button>

      <div style={styles.publishContainer}>
        <button
          onClick={onPublish}
          disabled={!canPublish || isPublishing}
          style={{
            ...styles.button,
            ...styles.publishButton,
            ...(!canPublish || isPublishing ? styles.buttonDisabled : {})
          }}
          aria-label="Publish roster"
          aria-busy={isPublishing}
          title={!canPublish ? publishDisabledReason : undefined}
        >
          {isPublishing ? (
            <>
              <span style={styles.spinner} aria-hidden="true">⟳</span>
              Publishing...
            </>
          ) : (
            'Publish'
          )}
        </button>
        {!canPublish && publishDisabledReason && (
          <span style={styles.tooltip} role="tooltip">
            {publishDisabledReason}
          </span>
        )}
      </div>
    </div>
  )
}

const styles = {
  toolbar: {
    display: 'flex',
    gap: '1rem',
    marginBottom: '1.5rem'
  },
  button: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: 500,
    borderRadius: '6px',
    border: 'none',
    cursor: 'pointer',
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    transition: 'all 0.2s'
  },
  saveDraftButton: {
    backgroundColor: '#6b7280',
    color: 'white'
  },
  publishButton: {
    backgroundColor: '#10b981',
    color: 'white'
  },
  buttonDisabled: {
    opacity: 0.5,
    cursor: 'not-allowed'
  },
  spinner: {
    display: 'inline-block',
    animation: 'spin 1s linear infinite'
  },
  publishContainer: {
    position: 'relative' as const
  },
  tooltip: {
    position: 'absolute' as const,
    top: '100%',
    left: 0,
    marginTop: '0.5rem',
    padding: '0.5rem',
    backgroundColor: '#1f2937',
    color: 'white',
    fontSize: '0.75rem',
    borderRadius: '4px',
    whiteSpace: 'nowrap' as const,
    zIndex: 10
  }
}