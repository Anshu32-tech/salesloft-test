import os
import logging
from contextlib import asynccontextmanager
from fastapi import FastAPI, HTTPException, Request
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
from datetime import datetime
from agents.roster_generation.workflow import create_roster_generation_workflow
from agents.roster_generation.tools import (
    SHIFT_TYPES,
    DAYS_IN_WEEK,
    build_slot_index,
)
from agents.observability import (
    extract_correlation_id_from_headers,
    CorrelationIdContext,
    redact_sensitive_data,
)

logger = logging.getLogger(__name__)

roster_workflow = None

@asynccontextmanager
async def lifespan(app: FastAPI):
    global roster_workflow
    try:
        roster_workflow = create_roster_generation_workflow()
        logger.info("Roster generation workflow initialized successfully")
    except Exception as e:
        logger.error(f"Failed to initialize roster workflow: {e}")
        raise
    yield

app = FastAPI(title="Roster Generation Agent API", lifespan=lifespan)

# The slot grid lives in roster_generation.tools so the prompt and this endpoint number the week's
# 21 slots identically - see the comment there.
_build_slot_index = build_slot_index


# Each labor law rule the backend sends describes one rule type, but every rule carries all three
# legacy numeric fields because com.vis.model.LaborLawRule's getters return 40/11/6 defaults
# regardless of rule_type. Reading those fields off the wrong rule would silently clamp a real
# limit, so dispatch on rule_type and only take the field that rule actually governs.
_RULE_FIELDS = {
    'MAX_WEEKLY_HOURS': (('max_hours_per_week',), 'maxHoursPerWeek', 'min'),
    'MIN_REST_BETWEEN_SHIFTS': (('min_rest_hours',), 'minRestHoursBetweenShifts', 'max'),
    'MAX_CONSECUTIVE_DAYS': (('max_consecutive_days',), 'maxConsecutiveDays', 'min'),
    'MAX_HOURS_PER_DAY': (('max_hours_per_day',), 'maxHoursPerDay', 'min'),
    'MAX_NIGHT_SHIFTS_PER_WEEK': (('max_night_shifts_per_week',), 'maxNightShiftsPerWeek', 'min'),
    'MAX_CONSECUTIVE_NIGHT_SHIFTS': (('max_consecutive_night_shifts',), 'maxConsecutiveNightShifts', 'min'),
    'MIN_WEEKLY_REST': (('min_weekly_rest_hours',), 'minWeeklyRestHours', 'max'),
}

# Applied when no configured rule supplies a value.
_CONSTRAINT_DEFAULTS = {
    'maxHoursPerWeek': 40,
    'minRestHoursBetweenShifts': 11,
    'maxHoursPerDay': 12,
    'shiftHoursRequiringBreak': 6,
    'breakMinutesPerShift': 30,
    'maxNightShiftsPerWeek': 4,
    'maxConsecutiveNightShifts': 3,
    'minWeeklyRestHours': 24,
}


def _apply(constraints: Dict[str, Any], key: str, value: Any, direction: str) -> None:
    """Record a constraint, keeping the most restrictive value when rules overlap."""
    if value is None:
        return
    current = constraints.get(key)
    if current is None:
        constraints[key] = value
    elif direction == 'min':
        constraints[key] = min(current, value)
    else:
        constraints[key] = max(current, value)


def build_labor_law_constraints(labor_law_rules: List[Dict[str, Any]]) -> Dict[str, Any]:
    """Fold every configured rule into one constraint dict.

    Previously only labor_law_rules[0] was read, so a facility whose first rule happened to be,
    say, MANDATORY_BREAKS lost its real MAX_WEEKLY_HOURS limit and silently fell back to defaults.
    """
    constraints: Dict[str, Any] = {}

    for rule in labor_law_rules or []:
        rule_type = (rule.get('rule_type') or '').strip().upper()

        if rule_type in _RULE_FIELDS:
            field_names, key, direction = _RULE_FIELDS[rule_type]
            for field in field_names:
                _apply(constraints, key, rule.get(field), direction)
        elif rule_type == 'MANDATORY_BREAKS':
            _apply(constraints, 'breakMinutesPerShift', rule.get('break_minutes'), 'max')
            _apply(constraints, 'shiftHoursRequiringBreak', rule.get('shift_hours_requiring_break'), 'min')
        else:
            # Unrecognised or absent rule_type keeps the original behaviour: read the legacy
            # fields straight off the rule. This is what keeps existing facilities working.
            _apply(constraints, 'maxHoursPerWeek', rule.get('max_hours_per_week'), 'min')
            _apply(constraints, 'minRestHoursBetweenShifts', rule.get('min_rest_hours'), 'max')
            _apply(constraints, 'maxConsecutiveDays', rule.get('max_consecutive_days'), 'min')

    for key, default in _CONSTRAINT_DEFAULTS.items():
        constraints.setdefault(key, default)

    return constraints

class LangGraphAgentRequest(BaseModel):
    input: Dict[str, Any]

class LangGraphAgentResponse(BaseModel):
    status: str
    result: Dict[str, Any]

@app.post("/agents/roster_generation/execute", response_model=LangGraphAgentResponse)
async def generate_roster(request: LangGraphAgentRequest, http_request: Request):
    try:
        correlation_id = extract_correlation_id_from_headers(dict(http_request.headers))
        CorrelationIdContext.set_correlation_id(correlation_id)

        input_data = request.input
        facility_id = input_data.get("facility_id", 0)
        
        logger.info(f"Received roster generation request for facility {facility_id}")
        logger.debug(f"Request payload: {redact_sensitive_data(request.model_dump())}")

        start_time = datetime.now()

        labor_laws_list = input_data.get('labor_law_rules', [])
        labor_laws = {
            'maxHoursPerDay': 9,
            'maxHoursPerWeek': 48,
            'minRestHoursBetweenShifts': 11,
            'maxConsecutiveDays': 6,
            'weeklyOffHours': 24,
            'breakAfterHours': 5,
            'breakDurationMins': 30,
            'maxSpreadOver': 10.5,
            'urgentSpreadOver': 12.0
        }
        if labor_laws_list:
            rule = labor_laws_list[0]
            if rule.get('max_hours_per_day') is not None:
                labor_laws['maxHoursPerDay'] = rule['max_hours_per_day']
            if rule.get('max_hours_per_week') is not None:
                labor_laws['maxHoursPerWeek'] = rule['max_hours_per_week']
            if rule.get('min_rest_hours') is not None:
                labor_laws['minRestHoursBetweenShifts'] = rule['min_rest_hours']
            if rule.get('max_consecutive_days') is not None:
                labor_laws['maxConsecutiveDays'] = rule['max_consecutive_days']
            if rule.get('weekly_off_hours') is not None:
                labor_laws['weeklyOffHours'] = rule['weekly_off_hours']
            if rule.get('break_after_hours') is not None:
                labor_laws['breakAfterHours'] = rule['break_after_hours']
            if rule.get('break_duration_mins') is not None:
                labor_laws['breakDurationMins'] = rule['break_duration_mins']
            if rule.get('max_spread_over') is not None:
                labor_laws['maxSpreadOver'] = rule['max_spread_over']
            if rule.get('urgent_spread_over') is not None:
                labor_laws['urgentSpreadOver'] = rule['urgent_spread_over']

        # Normalize active staff input to match the schema expected by nodes/tools (staffId, availableDates, unavailableDates)
        raw_staff = input_data.get('active_staff', [])
        normalized_staff = []
        for s in raw_staff:
            staff_id = s.get('id') or s.get('staffId')
            avail = s.get('availability', {}) or {}
            available_dates = avail.get('availableDates') or avail.get('available_dates') or []
            unavailable_dates = avail.get('unavailableDates') or avail.get('unavailable_dates') or []
            
            normalized_staff.append({
                'staffId': staff_id,
                'name': s.get('name'),
                'role': s.get('role'),
                'skills': s.get('skills', []),
                'availableDates': available_dates,
                'unavailableDates': unavailable_dates,
                'contract_hours': s.get('contract_hours', 40.0)
            })

        initial_state = {
            'week_start_date': input_data.get('target_week_start', ''),
            'facility_id': facility_id,
            'staff_availability': normalized_staff,
            'labor_law_constraints': labor_laws,
            'regional_holidays': input_data.get('holiday_calendar', []),
            'shift_templates': input_data.get('shift_templates', []),
            'generated_shifts': [],
            'previous_shifts': [],
            'previous_error_count': 0,
            'ai_suggestions': [],
            'compliance_issues': [],
            'holiday_warnings': [],
            'status': 'pending',
            'error': None,
            'validation_passed': False,
            'compliance_passed': False,
            'repair_attempts': 0
        }

        result = await roster_workflow.ainvoke(initial_state)

        elapsed_time = (datetime.now() - start_time).total_seconds()
        logger.info(f"Roster generation completed in {elapsed_time:.2f} seconds with status: {result.get('status')}")

        if result.get('status') == 'validation_failed':
            raise HTTPException(
                status_code=400,
                detail=result.get('error', 'Validation failed')
            )

        # Removed HTTP 422 on compliance failure to allow Java backend to receive compliance issues in response

        if result.get('status') in ['generation_failed', 'compliance_check_failed', 'optimization_failed', 'formatting_failed']:
            raise HTTPException(
                status_code=500,
                detail=result.get('error', 'LangGraph workflow execution failed')
            )

        slot_index = _build_slot_index(input_data.get('target_week_start', ''))
        filled_slots = set()

        holiday_dates = set()
        for holiday in input_data.get('holiday_calendar', []) or []:
            try:
                holiday_dates.add(datetime.fromisoformat(holiday['date']).date())
            except (KeyError, TypeError, ValueError):
                logger.warning(f"Skipping unparseable holiday entry: {holiday!r}")

        proposed_assignments = []
        for s in result.get("generated_shifts", []):
            try:
                st = datetime.fromisoformat(s['startTime'])
                et = datetime.fromisoformat(s['endTime'])
                
                # Normalize shiftType string to uppercase for robust slot_index matching
                shift_type = s.get('shiftType')
                if shift_type:
                    shift_type = shift_type.strip().upper()
                
                slot_key = (st.date(), shift_type)
                filled_slots.add(slot_key)
                proposed_assignments.append({
                    "staff_id": s['staffId'],
                    "shift_id": slot_index.get(slot_key),
                    "date": st.date().isoformat(),
                    "start_time": st.time().isoformat(),
                    "end_time": et.time().isoformat()
                })
            except Exception as e:
                logger.warning(f"Failed to parse shift times: {e}")

        # Holiday-caused gaps are expected (staff must opt in to work a holiday) and are
        # already surfaced separately via holiday_warnings, so they're excluded here to
        # avoid double-reporting an intentional gap as a scheduling failure.
        unfilled_shifts = [
            {
                "shift_id": slot_id,
                "date": slot_date.isoformat(),
                "shift_type": shift_type,
                "reason": "No staff member could be assigned to this shift within the configured constraints"
            }
            for (slot_date, shift_type), slot_id in sorted(slot_index.items(), key=lambda item: item[1])
            if (slot_date, shift_type) not in filled_slots and slot_date not in holiday_dates
        ]

        if unfilled_shifts:
            logger.info(f"{len(unfilled_shifts)} of {len(slot_index)} shift slots left unfilled")

        compliance_risks = []
        for issue in result.get("compliance_issues", []):
            compliance_risks.append({
                "type": issue.get('type'),
                "severity": issue.get('severity'),
                "description": issue.get('message'),
                "affected_staff_ids": issue.get('affectedStaffIds', [])
            })
            
        unresolved_warnings = []
        for w in result.get("holiday_warnings", []):
            unresolved_warnings.append(w.get("message", ""))
            
        optimization_notes = []
        for s in result.get("ai_suggestions", []):
            optimization_notes.append(s.get("message", ""))

        output_result = {
            "proposed_assignments": proposed_assignments,
            "unfilled_shifts": unfilled_shifts,
            "compliance_risks": compliance_risks,
            "optimization_notes": optimization_notes,
            "unresolved_warnings": unresolved_warnings,
            "rationale_agent1": "Generated by LangGraph Roster Agent",
            "rationale_agent2": "Compliance and optimization passes completed"
        }

        response = LangGraphAgentResponse(
            status="success",
            result=output_result
        )

        logger.debug(f"Response payload: {redact_sensitive_data(response.model_dump())}")
        return response

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Unexpected error in roster generation: {e}")
        raise HTTPException(
            status_code=500,
            detail=f"Internal server error: {str(e)}"
        )
    finally:
        CorrelationIdContext.clear()

@app.get("/health")
async def health_check():
    return {"status": "healthy", "service": "roster_generation_agent"}

@app.exception_handler(Exception)
async def global_exception_handler(request: Request, exc: Exception):
    logger.error(f"Unhandled exception: {exc}")
    return JSONResponse(
        status_code=500,
        content={"detail": "Internal server error"}
    )
