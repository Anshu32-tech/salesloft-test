import { useState, useEffect, useRef, useCallback } from 'react'
import { useAuth } from '../hooks/useAuth'
import { useRoster } from '../hooks/useRoster'
import RosterGrid from '../components/RosterGrid'
import RosterToolbar from '../components/RosterToolbar'
import RosterStatusBanner from '../components/RosterStatusBanner'
import PublishConfirmationModal from '../components/PublishConfirmationModal'
import RosterGenerateButton from '../components/RosterGenerateButton'
import UnfilledShiftIndicator from '../components/UnfilledShiftIndicator'
import RosterExportButton from '../components/RosterExportButton'
import type { RosterGenerationResponse, AssignmentDTO } from '../types/rosterGeneration.types'
import type { ComplianceResult } from '../types/compliance.types'
import ComplianceReviewPanel from '../components/ComplianceReviewPanel'
import PublishBlockedBanner from '../components/PublishBlockedBanner'

export default function WeeklyRosterPage() {
  const { user } = useAuth()
  const {
    roster,
    isLoading,
    isSaving,
    isPublishing,
    error,
    hasUnsavedChanges,
    fetchRoster,
    saveDraft,
    publish,
    clearError
  } = useRoster()

  const [weekIdentifier, setWeekIdentifier] = useState('')
  const [showPublishModal, setShowPublishModal] = useState(false)
  const [publishViolations, setPublishViolations] = useState<string[]>([])
  const [generationState, setGenerationState] = useState<'idle' | 'generating' | 'success' | 'error'>('idle')
  const [generationResponse, setGenerationResponse] = useState<RosterGenerationResponse | null>(null)
  const [generationError, setGenerationError] = useState<string | null>(null)
  const [showOverwriteConfirm, setShowOverwriteConfirm] = useState(false)
  const [pendingGeneration, setPendingGeneration] = useState(false)
  const [complianceData, setComplianceData] = useState<ComplianceResult | null>(null)
  const [complianceStale, setComplianceStale] = useState(false)
  const [complianceRecheckTrigger, setComplianceRecheckTrigger] = useState(0)
  const [showPublishBlockedBanner, setShowPublishBlockedBanner] = useState(false)
  const compliancePanelRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const today = new Date()
    const defaultWeek = getIsoWeekString(today)
    setWeekIdentifier(defaultWeek)

    if (user?.facilityScope?.facilityId) {
      fetchRoster(defaultWeek, user.facilityScope.facilityId.toString())
    }
  }, [user, fetchRoster])

  const handleSaveDraft = async () => {
    if (!roster || !user?.facilityScope?.facilityId) return

    try {
      await saveDraft({
        rosterId: roster.rosterId,
        weekIdentifier: roster.weekIdentifier,
        facilityId: roster.facilityId,
        version: roster.version,
        assignments: roster.assignments.map(a => ({
          assignmentId: a.assignmentId,
          staffId: a.staffId,
          shiftTemplateId: a.shiftTemplateId,
          dayOfWeek: a.dayOfWeek,
          startTime: a.startTime,
          endTime: a.endTime
        }))
      })
      setComplianceStale(true)
      // Saving changes the roster the last compliance result was computed against, so
      // re-run the check instead of only flagging the panel as stale.
      setComplianceRecheckTrigger(prev => prev + 1)
    } catch (err) {
      console.error('Failed to save draft:', err)
    }
  }

  const handlePublishClick = async () => {
    if (!roster) return

    if (roster.status === 'PUBLISHED') {
      setPublishViolations(['Roster is already published'])
      setShowPublishModal(true)
      return
    }

    if (roster.assignments.length === 0) {
      setPublishViolations(['Cannot publish an empty roster'])
      setShowPublishModal(true)
      return
    }

    // Always allow publish — compliance issues are shown as info only
    setPublishViolations([])
    setShowPublishModal(true)
    setShowPublishBlockedBanner(false)
  }

  const handlePublishConfirm = async () => {
    if (!roster) return

    try {
      await publish(roster.rosterId, roster.version)
      setShowPublishModal(false)
      setComplianceRecheckTrigger(prev => prev + 1)
      setComplianceStale(false)
    } catch (err) {
      console.error('Failed to publish roster:', err)
      setShowPublishModal(false)
    }
  }

  const handlePublishCancel = () => {
    setShowPublishModal(false)
    setPublishViolations([])
  }

  const handleWeekChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newWeek = e.target.value
    setWeekIdentifier(newWeek)
    setGenerationState('idle')
    setGenerationResponse(null)
    setGenerationError(null)
    setComplianceStale(false)
    setShowPublishBlockedBanner(false)
    if (user?.facilityScope?.facilityId) {
      fetchRoster(newWeek, user.facilityScope.facilityId.toString())
    }
  }

  // Resolves the pending overwrite prompt. Held in a ref so the modal's buttons can
  // settle the promise the generate button is awaiting before it sends any request.
  const overwriteResolverRef = useRef<((confirmed: boolean) => void) | null>(null)

  const confirmBeforeGenerate = useCallback((): Promise<boolean> => {
    if (!roster || roster.assignments.length === 0) {
      return Promise.resolve(true)
    }

    setShowOverwriteConfirm(true)
    setPendingGeneration(true)
    return new Promise<boolean>(resolve => {
      overwriteResolverRef.current = resolve
    })
  }, [roster])

  const handleGenerateStart = () => {
    setGenerationState('generating')
    setGenerationResponse(null)
    setGenerationError(null)
  }

  const handleGenerateSuccess = (response: RosterGenerationResponse) => {
    setGenerationState('success')
    setGenerationResponse(response)
    setGenerationError(null)
    setPendingGeneration(false)
    setShowOverwriteConfirm(false)
    
    if (user?.facilityScope?.facilityId) {
      fetchRoster(weekIdentifier, user.facilityScope.facilityId.toString())
    }
  }

  const handleGenerateError = (errorMessage: string) => {
    setGenerationState('error')
    setGenerationError(errorMessage)
    setGenerationResponse(null)
    setPendingGeneration(false)
    setShowOverwriteConfirm(false)
  }

  const handleOverwriteConfirm = () => {
    setShowOverwriteConfirm(false)
    setPendingGeneration(false)
    overwriteResolverRef.current?.(true)
    overwriteResolverRef.current = null
  }

  const handleOverwriteCancel = () => {
    setShowOverwriteConfirm(false)
    setPendingGeneration(false)
    overwriteResolverRef.current?.(false)
    overwriteResolverRef.current = null
  }

  const handleComplianceChange = useCallback((result: ComplianceResult | null) => {
    setComplianceData(result)
    if (result) {
      // Fresh results just landed, so the panel is no longer showing stale data.
      setComplianceStale(false)
      if (!result.publishBlocked) {
        setShowPublishBlockedBanner(false)
      }
    }
  }, [])

  const getWeekStartDate = (weekId: string): string => {
    if (!weekId) return ''
    const parts = weekId.split('-W')
    if (parts.length !== 2) return ''
    const year = parseInt(parts[0], 10)
    const week = parseInt(parts[1], 10)
    if (isNaN(year) || isNaN(week)) return ''
    const jan4 = new Date(Date.UTC(year, 0, 4))
    const jan4Day = jan4.getUTCDay() || 7
    const mondayOfJan4Week = new Date(Date.UTC(year, 0, 4 - (jan4Day - 1)))
    const startOfWeek = new Date(mondayOfJan4Week.getTime() + (week - 1) * 7 * 86400000)
    return startOfWeek.toISOString().split('T')[0]
  }

  const canPublish = roster?.status === 'DRAFT' && roster.assignments.length > 0
  const isFacilityManager = user?.role === 'FACILITY_MANAGER'
  const canExport = isFacilityManager && roster && (roster.status === 'FINALIZED' || roster.status === 'PUBLISHED')

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Weekly Roster</h1>
        <div style={styles.weekSelector}>
          <label htmlFor="week-selector" style={styles.weekLabel}>
            Week:
          </label>
          <input
            id="week-selector"
            type="week"
            value={weekIdentifier}
            onChange={handleWeekChange}
            style={styles.weekInput}
            aria-label="Select week"
          />
        </div>
      </div>

      <div role="status" aria-live="polite" aria-atomic="true" style={styles.srOnly}>
        {generationState === 'generating' && 'Generating roster, please wait...'}
        {generationState === 'success' && 'Roster generation completed successfully'}
        {generationState === 'error' && `Roster generation failed: ${generationError}`}
      </div>

      {isLoading ? (
        <div style={styles.loadingState} role="status" aria-live="polite">
          <p>Loading roster...</p>
        </div>
      ) : roster ? (
        <>
          <RosterStatusBanner
            status={roster.status}
            version={roster.version}
            hasUnsavedChanges={hasUnsavedChanges}
            errorMessage={error}
            onDismissWarning={clearError}
          />

          <div style={styles.toolbarContainer}>
            <RosterGenerateButton
              weekStartDate={getWeekStartDate(weekIdentifier)}
              facilityId={user?.facilityScope?.facilityId}
              onGenerateStart={handleGenerateStart}
              onGenerateSuccess={handleGenerateSuccess}
              onGenerateError={handleGenerateError}
              confirmBeforeGenerate={confirmBeforeGenerate}
              disabled={generationState === 'generating' || pendingGeneration}
            />

            <RosterToolbar
              onSaveDraft={handleSaveDraft}
              onPublish={handlePublishClick}
              isSaving={isSaving}
              isPublishing={isPublishing}
              canPublish={canPublish}
              publishDisabledReason={
                roster.status === 'PUBLISHED'
                  ? 'Roster is already published'
                  : roster.assignments.length === 0
                    ? 'Cannot publish an empty roster'
                    : undefined
              }
            />

            {canExport && (
              <RosterExportButton
                rosterId={roster.rosterId}
                rosterStatus={roster.status}
                disabled={false}
              />
            )}
          </div>

          {generationState === 'error' && generationError && (
            <div style={styles.errorBanner} role="alert">
              <span style={styles.errorIcon} aria-hidden="true">⚠️</span>
              <span>{generationError}</span>
            </div>
          )}

          {generationState === 'success' && generationResponse && (
            <UnfilledShiftIndicator unfilledShifts={generationResponse.unfilledShifts ?? []} />
          )}

          {showPublishBlockedBanner && complianceData && (
            <PublishBlockedBanner
              violationCount={complianceData.violations.length}
              errorCount={complianceData.violations.filter(v => v.severity === 'ERROR').length}
              warningCount={complianceData.violations.filter(v => v.severity === 'WARNING').length}
            />
          )}

          <div ref={compliancePanelRef}>
            <ComplianceReviewPanel
              rosterId={roster.rosterId}
              facilityId={user?.facilityScope?.facilityId || 0}
              weekStartDate={getWeekStartDate(weekIdentifier)}
              triggerRecheck={complianceRecheckTrigger}
              onComplianceChange={handleComplianceChange}
            />
          </div>

          {complianceStale && (
            <div style={styles.staleIndicator} role="status" aria-live="polite">
              <span style={styles.staleIcon} aria-hidden="true">⚠️</span>
              <span>Roster has been modified. Compliance status may be outdated.</span>
            </div>
          )}

          {roster.weekIdentifier === weekIdentifier && (
            <p role="status">Shift assignments: {roster.assignments.length}</p>
          )}

          <RosterGrid
            assignments={roster.assignments}
            generatedAssignments={generationResponse?.generatedAssignments}
          />

          <PublishConfirmationModal
            isOpen={showPublishModal}
            onConfirm={handlePublishConfirm}
            onCancel={handlePublishCancel}
            hasViolations={publishViolations.length > 0}
            violations={publishViolations}
          />

          {showOverwriteConfirm && (
            <div style={styles.modalOverlay} role="dialog" aria-modal="true" aria-labelledby="overwrite-dialog-title">
              <div style={styles.modalContent}>
                <h2 id="overwrite-dialog-title" style={styles.modalTitle}>
                  Confirm Roster Generation
                </h2>
                <p style={styles.modalText}>
                  This roster already contains {roster.assignments.length} assignment(s).
                  Generating a new roster may overwrite existing draft data. Do you want to continue?
                </p>
                <div style={styles.modalActions}>
                  <button
                    onClick={handleOverwriteCancel}
                    style={styles.cancelButton}
                    aria-label="Cancel generation"
                  >
                    Cancel
                  </button>
                  <button
                    onClick={handleOverwriteConfirm}
                    style={styles.confirmButton}
                    aria-label="Confirm and generate roster"
                  >
                    Continue
                  </button>
                </div>
              </div>
            </div>
          )}
        </>
      ) : (
        <div style={styles.emptyState} role="status">
          <h2>No Roster Found</h2>
          {error?.startsWith('No roster found') && <p>Shift assignments: 0</p>}
          <p style={{ marginBottom: '1.5rem' }}>No roster exists for the selected week. Create a new roster to get started.</p>
          <div style={{ display: 'flex', justifyContent: 'center' }}>
            <RosterGenerateButton
              weekStartDate={getWeekStartDate(weekIdentifier)}
              facilityId={user?.facilityScope?.facilityId}
              onGenerateStart={handleGenerateStart}
              onGenerateSuccess={handleGenerateSuccess}
              onGenerateError={handleGenerateError}
              confirmBeforeGenerate={confirmBeforeGenerate}
              disabled={generationState === 'generating' || pendingGeneration}
            />
          </div>
        </div>
      )}
    </div>
  )
}

function getIsoWeekString(date: Date): string {
  const d = new Date(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()))
  const dayNum = d.getUTCDay() || 7
  d.setUTCDate(d.getUTCDate() + 4 - dayNum)
  const year = d.getUTCFullYear()
  const yearStart = new Date(Date.UTC(year, 0, 1))
  const weekNumber = Math.ceil((((d.getTime() - yearStart.getTime()) / 86400000) + 1) / 7)
  return `${year}-W${weekNumber.toString().padStart(2, '0')}`
}

const styles = {
  container: {
    padding: '2rem',
    maxWidth: '1400px',
    margin: '0 auto'
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '2rem'
  },
  title: {
    fontSize: '2rem',
    fontWeight: 700,
    color: '#111827'
  },
  weekSelector: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem'
  },
  weekLabel: {
    fontSize: '0.875rem',
    fontWeight: 500,
    color: '#374151'
  },
  weekInput: {
    padding: '0.5rem',
    fontSize: '0.875rem',
    border: '1px solid #d1d5db',
    borderRadius: '6px'
  },
  toolbarContainer: {
    display: 'flex',
    gap: '1rem',
    marginBottom: '1.5rem'
  },
  loadingState: {
    padding: '3rem',
    textAlign: 'center' as const,
    color: '#6b7280',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  emptyState: {
    padding: '3rem',
    textAlign: 'center' as const,
    color: '#6b7280',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)'
  },
  errorBanner: {
    backgroundColor: '#fef2f2',
    border: '1px solid #fca5a5',
    borderRadius: '8px',
    padding: '1rem',
    marginBottom: '1.5rem',
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    color: '#991b1b'
  },
  errorIcon: {
    fontSize: '1.25rem'
  },
  staleIndicator: {
    backgroundColor: '#fffbeb',
    border: '1px solid #fcd34d',
    borderRadius: '8px',
    padding: '0.75rem 1rem',
    marginBottom: '1.5rem',
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    color: '#92400e',
    fontSize: '0.875rem'
  },
  staleIcon: {
    fontSize: '1rem'
  },
  srOnly: {
    position: 'absolute' as const,
    width: '1px',
    height: '1px',
    padding: 0,
    margin: '-1px',
    overflow: 'hidden',
    clip: 'rect(0, 0, 0, 0)',
    whiteSpace: 'nowrap' as const,
    border: 0
  },
  modalOverlay: {
    position: 'fixed' as const,
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000
  },
  modalContent: {
    backgroundColor: 'white',
    borderRadius: '8px',
    padding: '2rem',
    maxWidth: '500px',
    width: '90%',
    boxShadow: '0 10px 25px rgba(0, 0, 0, 0.2)'
  },
  modalTitle: {
    fontSize: '1.5rem',
    fontWeight: 600,
    color: '#111827',
    marginBottom: '1rem'
  },
  modalText: {
    fontSize: '0.875rem',
    color: '#6b7280',
    lineHeight: '1.5',
    marginBottom: '1.5rem'
  },
  modalActions: {
    display: 'flex',
    gap: '1rem',
    justifyContent: 'flex-end'
  },
  cancelButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: 500,
    borderRadius: '6px',
    border: '1px solid #d1d5db',
    backgroundColor: 'white',
    color: '#374151',
    cursor: 'pointer'
  },
  confirmButton: {
    padding: '0.625rem 1.25rem',
    fontSize: '0.875rem',
    fontWeight: 500,
    borderRadius: '6px',
    border: 'none',
    backgroundColor: '#3b82f6',
    color: 'white',
    cursor: 'pointer'
  }
}