export type ComplianceSeverity = 'ERROR' | 'WARNING' | 'BLOCKING'

// NOT_EVALUATED means no labor law rules are configured for the facility, so nothing was checked.
// It is deliberately distinct from PASS, which asserts the roster was checked and met every limit.
export type ComplianceStatus = 'PASS' | 'WARNING' | 'BLOCKED' | 'NOT_EVALUATED'

export interface ComplianceViolation {
  violationId: string
  ruleCode: string
  severity: ComplianceSeverity
  message: string
  affectedAssignmentId: number | null
  affectedDate: string | null
  remediationHint: string | null
}

export interface ComplianceResult {
  rosterId: number
  weekStartDate: string
  overallStatus: ComplianceStatus
  publishBlocked: boolean
  violations: ComplianceViolation[]
  checkedAt: string
}

export interface ComplianceError {
  message: string
  statusCode?: number
}