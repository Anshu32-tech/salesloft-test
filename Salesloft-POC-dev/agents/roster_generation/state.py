from typing import TypedDict, List, Dict, Optional

class RosterGenerationState(TypedDict):
    week_start_date: str
    facility_id: int
    staff_availability: List[Dict]
    labor_law_constraints: Dict
    regional_holidays: List[Dict]
    shift_templates: List[Dict]
    generated_shifts: List[Dict]
    # The first attempt's shifts and its ERROR count, stashed when a repair pass runs so the better
    # of the two can be kept. These must be declared here: LangGraph derives its state channels from
    # this TypedDict and drops keys that aren't in it.
    previous_shifts: List[Dict]
    previous_error_count: int
    ai_suggestions: List[Dict]
    compliance_issues: List[Dict]
    holiday_warnings: List[Dict]
    status: str
    error: Optional[str]
    validation_passed: bool
    compliance_passed: bool
    repair_attempts: int