// These types mirror com.vis.dto.RosterGenerationResponse and the DTOs it nests.
// Keep them in sync with the backend - the two sides previously disagreed on field
// names entirely, which crashed the generation success screen on every run.

export interface RosterGenerationRequest {
  weekStartDate: string
  facilityId?: number
}

/** com.vis.dto.AssignmentSummary */
export interface AssignmentDTO {
  staffId: number
  shiftId: number
  date: string
  startTime: string
  endTime: string
}

/** com.vis.dto.GeneratedShiftDto */
export interface GeneratedShiftDTO {
  staffId: number
  staffName: string
  startTime: string
  endTime: string
  shiftType: string
  isHoliday: boolean
}

/** com.vis.dto.AiSuggestionDto */
export interface AiSuggestionDTO {
  type: string
  message: string
  affectedStaffIds?: number[]
}

/** com.vis.dto.HolidayWarningDto */
export interface HolidayWarningDTO {
  date: string
  holidayName: string
  message: string
  insufficientCoverage?: boolean
}

/** com.vis.dto.UnfilledShiftSummary */
export interface UnfilledShiftDTO {
  shiftId: number
  date: string
  reason: string
}

export interface RosterGenerationResponse {
  rosterId: number
  weekStartDate: string
  facilityId: number
  correlationId?: string
  status: string
  generatedShifts?: GeneratedShiftDTO[]
  generatedAssignments: AssignmentDTO[]
  unfilledShifts: UnfilledShiftDTO[]
  aiSuggestions?: AiSuggestionDTO[]
  complianceIssues?: unknown[]
  holidayWarnings?: HolidayWarningDTO[]
  optimizationNotes?: string[]
  unresolvedWarnings?: string[]
  rationaleAgent1?: string
  rationaleAgent2?: string
  generatedAt?: string
}
