import { useState } from 'react'

interface RosterGenerateButtonProps {
  weekStartDate: string
  facilityId?: number
  onGenerateStart: () => void
  onGenerateSuccess: (response: any) => void
  onGenerateError: (error: string) => void
  /**
   * Optional gate resolved before any request is sent - used to confirm overwriting a
   * roster that already has assignments. Resolving false cancels generation entirely.
   */
  confirmBeforeGenerate?: () => Promise<boolean>
  disabled?: boolean
  disabledReason?: string
}

export default function RosterGenerateButton({
  weekStartDate,
  facilityId,
  onGenerateStart,
  onGenerateSuccess,
  onGenerateError,
  confirmBeforeGenerate,
  disabled = false,
  disabledReason
}: RosterGenerateButtonProps) {
  const [isGenerating, setIsGenerating] = useState(false)

  const handleGenerate = async () => {
    if (disabled || isGenerating) return

    if (confirmBeforeGenerate && !(await confirmBeforeGenerate())) {
      return
    }

    setIsGenerating(true)
    onGenerateStart()

    try {
      const { generateRoster } = await import('../api/rosterGenerationApi')
      const response = await generateRoster({
        weekStartDate,
        facilityId
      })
      onGenerateSuccess(response)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to generate roster'
      onGenerateError(errorMessage)
    } finally {
      setIsGenerating(false)
    }
  }

  return (
    <button
      onClick={handleGenerate}
      disabled={disabled || isGenerating}
      style={{
        ...styles.button,
        ...(disabled || isGenerating ? styles.buttonDisabled : {})
      }}
      aria-label="Generate draft roster using AI"
      aria-busy={isGenerating}
      title={disabled && disabledReason ? disabledReason : undefined}
    >
      {isGenerating ? (
        <>
          <span style={styles.spinner} aria-hidden="true">⟳</span>
          <span>Generating...</span>
        </>
      ) : (
        <>
          <span style={styles.icon} aria-hidden="true">✨</span>
          <span>Generate Draft</span>
        </>
      )}
    </button>
  )
}

const styles = {
  button: {
    padding: '0.625rem 1.25rem',
    height: '38px',
    boxSizing: 'border-box' as const,
    fontSize: '0.875rem',
    fontWeight: 500,
    borderRadius: '6px',
    border: 'none',
    cursor: 'pointer',
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    transition: 'all 0.2s',
    backgroundColor: '#3b82f6',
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
  icon: {
    fontSize: '1rem'
  }
}