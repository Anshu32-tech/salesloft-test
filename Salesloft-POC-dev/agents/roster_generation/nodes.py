import os
import json
import asyncio
import logging
from datetime import date, datetime, time, timedelta
from typing import Dict, List

import httpx
from pydantic import BaseModel, Field

from agents.observability import propagate_correlation_id_to_backend
from agents.roster_generation.tools import (
    REQUIRED_STAFF_PER_SLOT,
    SHIFT_LENGTH_HOURS,
    build_slots,
    compute_capacity,
)

logger = logging.getLogger(__name__)

SHIFT_TYPE_ORDER = ("MORNING", "AFTERNOON", "NIGHT")
SHIFT_WINDOWS = {
    "MORNING": (time(6, 0), time(14, 0)),
    "AFTERNOON": (time(14, 0), time(22, 0)),
    "NIGHT": (time(22, 0), time(6, 0)),
}


class ProposedShift(BaseModel):
    staffId: int
    startTime: str
    endTime: str
    shiftType: str
    isHoliday: bool


class RosterPlanOutput(BaseModel):
    shifts: List[ProposedShift]
    notes: List[str] = Field(default_factory=list)


def _parse_iso_date(value: str) -> date:
    return datetime.fromisoformat(value).date()


def _week_dates(week_start_date: str) -> List[date]:
    week_start = _parse_iso_date(week_start_date)
    return [week_start + timedelta(days=offset) for offset in range(7)]


def _holiday_dates(regional_holidays: List[Dict]) -> set[date]:
    holidays: set[date] = set()
    for holiday in regional_holidays or []:
        holiday_date = holiday.get("date")
        if not holiday_date:
            continue
        try:
            holidays.add(_parse_iso_date(holiday_date))
        except ValueError:
            logger.warning("Skipping unparseable holiday date: %s", holiday_date)
    return holidays


def _is_allowed_date(staff: Dict, current_date: date, holiday_dates: set[date]) -> bool:
    date_str = current_date.isoformat()
    available_dates = {str(value) for value in (staff.get("availableDates") or [])}
    unavailable_dates = {str(value) for value in (staff.get("unavailableDates") or [])}

    if date_str in unavailable_dates:
        return False

    if current_date in holiday_dates:
        return bool(available_dates) and date_str in available_dates

    return not available_dates or date_str in available_dates


def _sort_staff(staff: Dict) -> tuple:
    role = str(staff.get("role") or "").upper()
    if role == "DOCTOR":
        role_rank = 0
    elif role == "NURSE":
        role_rank = 1
    else:
        role_rank = 2

    staff_id = staff.get("staffId") or staff.get("id") or 0
    return role_rank, staff_id


def _build_shift_groups(staff_availability: List[Dict]) -> Dict[str, List[Dict]]:
    groups = {shift_type: [] for shift_type in SHIFT_TYPE_ORDER}
    ordered_staff = sorted(staff_availability or [], key=_sort_staff)

    doctors = [staff for staff in ordered_staff if str(staff.get("role") or "").upper() == "DOCTOR"]
    others = [staff for staff in ordered_staff if str(staff.get("role") or "").upper() != "DOCTOR"]

    for index, staff in enumerate(doctors[:len(SHIFT_TYPE_ORDER)]):
        groups[SHIFT_TYPE_ORDER[index]].append(staff)

    remaining_staff = doctors[len(SHIFT_TYPE_ORDER):] + others
    for staff in remaining_staff:
        shift_type = min(
            SHIFT_TYPE_ORDER,
            key=lambda candidate: (len(groups[candidate]), SHIFT_TYPE_ORDER.index(candidate))
        )
        groups[shift_type].append(staff)

    return groups


def _shift_window_for(shift_type: str, current_date: date) -> tuple[datetime, datetime]:
    normalized = shift_type.upper()
    start_time, end_time = SHIFT_WINDOWS.get(normalized, SHIFT_WINDOWS["MORNING"])

    start_dt = datetime.combine(current_date, start_time)
    end_dt = datetime.combine(current_date, end_time)
    if end_dt <= start_dt:
        end_dt += timedelta(days=1)

    return start_dt, end_dt


def _slot_id_for(week_start_date: str, current_date: date, shift_type: str) -> int:
    week_start = _parse_iso_date(week_start_date)
    shift_index = SHIFT_TYPE_ORDER.index(shift_type.upper())
    day_offset = (current_date - week_start).days
    return day_offset * len(SHIFT_TYPE_ORDER) + shift_index + 1


def _deterministic_shift_plan(state: Dict) -> List[Dict]:
    week_dates = _week_dates(state["week_start_date"])
    holiday_dates = _holiday_dates(state.get("regional_holidays", []))
    groups = _build_shift_groups(state.get("staff_availability", []))

    generated_shifts: List[Dict] = []

    for shift_index, shift_type in enumerate(SHIFT_TYPE_ORDER):
        members = groups[shift_type]
        for member_index, staff in enumerate(members):
            allowed_dates = [
                current_date
                for current_date in week_dates
                if _is_allowed_date(staff, current_date, holiday_dates)
            ]

            if not allowed_dates:
                logger.warning(
                    "No valid dates available for staff %s in shift group %s",
                    staff.get("staffId") or staff.get("id"),
                    shift_type,
                )
                continue

            target_work_days = min(6, len(allowed_dates))
            if len(allowed_dates) > target_work_days:
                off_index = (shift_index + member_index) % len(allowed_dates)
                work_dates = [
                    current_date
                    for idx, current_date in enumerate(allowed_dates)
                    if idx != off_index
                ][:target_work_days]
            else:
                work_dates = allowed_dates[:target_work_days]

            staff_id = staff.get("staffId") or staff.get("id")
            for current_date in work_dates:
                start_dt, end_dt = _shift_window_for(shift_type, current_date)
                generated_shifts.append({
                    "staffId": staff_id,
                    "staffName": staff.get("name") or f"Staff {staff_id}",
                    "startTime": start_dt.isoformat(),
                    "endTime": end_dt.isoformat(),
                    "shiftType": shift_type,
                    "isHoliday": current_date in holiday_dates,
                    "shiftId": _slot_id_for(state["week_start_date"], current_date, shift_type),
                })

    generated_shifts.sort(key=lambda shift: (shift["startTime"], shift["shiftType"], shift["staffId"]))
    return generated_shifts


def _target_staff_per_slot(state: Dict) -> int:
    active_staff_count = len(state.get("staff_availability", []))
    return max(1, active_staff_count // len(SHIFT_TYPE_ORDER))


async def validate_inputs_node(state: Dict) -> Dict:
    try:
        logger.info(f"Validating inputs for facility {state.get('facility_id')}")

        if not state.get('week_start_date'):
            state['error'] = 'Missing required field: weekStartDate'
            state['status'] = 'validation_failed'
            state['validation_passed'] = False
            return state

        if not state.get('facility_id'):
            state['error'] = 'Missing required field: facilityId'
            state['status'] = 'validation_failed'
            state['validation_passed'] = False
            return state

        if not state.get('staff_availability') or len(state.get('staff_availability', [])) == 0:
            state['error'] = 'Missing required field: staffAvailability'
            state['status'] = 'validation_failed'
            state['validation_passed'] = False
            return state

        if not state.get('labor_law_constraints'):
            state['error'] = 'Missing required field: laborLawConstraints'
            state['status'] = 'validation_failed'
            state['validation_passed'] = False
            return state

        if state.get('regional_holidays') is None:
            state['error'] = 'Missing required field: regionalHolidays'
            state['status'] = 'validation_failed'
            state['validation_passed'] = False
            return state

        backend_url = os.getenv('BACKEND_SERVICE_URL', 'http://localhost:8080')
        outbound_headers = propagate_correlation_id_to_backend({})

        async with httpx.AsyncClient(timeout=5, headers=outbound_headers) as client:
            try:
                facility_response = await client.get(
                    f"{backend_url}/api/facilities/{state['facility_id']}",
                    timeout=3
                )
                if facility_response.status_code == 404:
                    state['error'] = f"Facility {state['facility_id']} not found"
                    state['status'] = 'validation_failed'
                    state['validation_passed'] = False
                    return state
            except httpx.HTTPError as e:
                logger.error(f"Failed to validate facility: {e}")
                state['error'] = f"Unable to reach backend to validate facility {state['facility_id']}: {e}"
                state['status'] = 'validation_failed'
                state['validation_passed'] = False
                return state

            async def check_staff(staff_id):
                try:
                    staff_response = await client.get(
                        f"{backend_url}/api/staff/{staff_id}",
                        timeout=3
                    )
                    if staff_response.status_code == 404:
                        return staff_id, 'not_found', None
                    return staff_id, 'ok', None
                except httpx.HTTPError as e:
                    return staff_id, 'error', e

            staff_ids = [
                staff_avail.get('staffId')
                for staff_avail in state.get('staff_availability', [])
                if staff_avail.get('staffId')
            ]

            results = await asyncio.gather(*(check_staff(sid) for sid in staff_ids))

            for staff_id, outcome, err in results:
                if outcome == 'not_found':
                    state['error'] = f"Staff member {staff_id} not found"
                    state['status'] = 'validation_failed'
                    state['validation_passed'] = False
                    return state
                if outcome == 'error':
                    logger.error(f"Failed to validate staff {staff_id}: {err}")
                    state['error'] = f"Unable to reach backend to validate staff {staff_id}: {err}"
                    state['status'] = 'validation_failed'
                    state['validation_passed'] = False
                    return state

        state['validation_passed'] = True
        state['status'] = 'validated'
        logger.info("Input validation passed")
        return state

    except Exception as e:
        logger.error(f"Error in validate_inputs_node: {e}")
        state['error'] = f"Validation error: {str(e)}"
        state['status'] = 'validation_failed'
        state['validation_passed'] = False
        return state


def _format_slot_table(slots: List[Dict]) -> str:
    lines = ["slot_id | day | date | shiftType | startTime | endTime"]
    for slot in slots:
        lines.append(
            f"{slot['slot_id']} | {slot['day_name']} | {slot['date']} | {slot['shift_type']} | "
            f"{slot['start_time']} | {slot['end_time']}"
        )
    return "\n".join(lines)


def _build_repair_section(state: Dict) -> str:
    """Feed the previous attempt's blocking violations back to the model."""
    errors = [
        issue for issue in state.get('compliance_issues', [])
        if issue.get('severity') == 'ERROR'
    ]
    if not errors:
        return ""

    violations = "\n".join(f"- {issue.get('type')}: {issue.get('message')}" for issue in errors)
    return f"""

=== THIS IS A CORRECTION PASS ===
Your previous roster was rejected. It contained these blocking violations:
{violations}

Previous assignments that produced them:
{json.dumps(state.get('generated_shifts', []), indent=2, default=str)}

Produce a corrected roster that fixes every violation above. It is far better to leave a slot
unfilled (and explain why in notes) than to submit an assignment that repeats any of them.
"""


def _build_capacity_note(state: Dict, constraints: Dict, slot_count: int) -> str:
    """Spell out how many slots the staff pool can legally cover.

    Every shift is 8 hours, so maxHoursPerWeek fixes a hard per-person shift budget. The model
    consistently failed to derive this and over-assigned, so it is computed here instead - the same
    reason the slot datetimes are precomputed rather than described.
    """
    max_hours = constraints.get('maxHoursPerWeek')
    staff_count = len(state.get('staff_availability', []) or [])
    shifts_per_staff, capacity = compute_capacity(staff_count, max_hours)
    if capacity is None:
        return ""

    must_leave = max(slot_count - capacity, 0)

    note = f"""
=== CAPACITY BUDGET (derived from the constraints above - do not exceed) ===
Every shift is {SHIFT_LENGTH_HOURS} hours long.
- maxHoursPerWeek is {max_hours}, so each staff member may work AT MOST {shifts_per_staff} shifts this week.
- There are {staff_count} staff, so at most {capacity} of the {slot_count} slots can be covered."""

    if must_leave:
        note += f"""
- You MUST therefore leave AT LEAST {must_leave} slots completely unfilled. This is required, not a
  failure. Choose which slots to drop and record each one in notes."""
    return note + "\n"


def _build_roster_prompt(state: Dict) -> str:
    constraints = state.get('labor_law_constraints', {}) or {}
    slots = build_slots(state['week_start_date'])

    return f"""You are an expert workforce roster planner. Generate a weekly staff roster.

Facility ID: {state['facility_id']}
Week start date: {state['week_start_date']}

There are 3 shifts per day for 7 days = 21 shift slots total:
- MORNING:   06:00-14:00
- AFTERNOON: 14:00-22:00
- NIGHT:     22:00-06:00 (next calendar day)

Staff availability (list of {{staffId, availableDates, unavailableDates, role}}):
{state['staff_availability']}

Labor law constraints:
{state['labor_law_constraints']}

=== LABOR LAW CONSTRAINTS ===
{json.dumps(constraints, indent=2, default=str)}
{_build_capacity_note(state, constraints, len(slots))}

=== REGIONAL HOLIDAYS ===
{json.dumps(state.get('regional_holidays', []), indent=2, default=str)}

=== SHIFT TEMPLATES (advisory role/skill hints) ===
{json.dumps(state.get('shift_templates', []), indent=2, default=str)}

CORE ASSIGNMENT MODEL — READ CAREFULLY:
- Each shift slot (e.g. MORNING on 2026-08-11) CAN and SHOULD have MULTIPLE staff assigned to it.
- Think of it like a real workplace: on MORNING shift, 3 nurses and 2 doctors all work together.
- Generate one assignment record per (staffId, shiftType, date) combination.
- Every staff member MUST be assigned to exactly 6 working days in the week (unless a holiday reduces available days).

Rules you MUST follow:
1. EVERY staff member must work exactly 6 days out of 7 — leave exactly 1 day off per staff member.
   - If there are N holidays in the week, staff must work 6-N days and get 1 weekly off + N holidays free.
2. A staff member is NOT available on a given date if that date is in their unavailableDates.
3. HOLIDAYS: Do NOT assign any staff on a regional holiday date unless the staff member explicitly opted in (holiday date is in their availableDates).
4. If a staff member's availableDates is empty, treat them as available every non-holiday day (unless in unavailableDates).
5. MINIMUM REST BETWEEN CONSECUTIVE SHIFTS: The gap between the END of one shift and the START of the next shift for the same person must be at least {state['labor_law_constraints'].get('minRestHoursBetweenShifts', 11)} hours.
   - Valid consecutive shift patterns (respect the 11-hour rest rule):
     * MORNING (ends 14:00) → next day MORNING (starts 06:00): gap = 16h ✓
     * MORNING (ends 14:00) → next day AFTERNOON (starts 14:00): gap = 24h ✓
     * MORNING (ends 14:00) → next day NIGHT (starts 22:00): gap = 32h ✓
     * AFTERNOON (ends 22:00) → next day AFTERNOON (starts 14:00): gap = 16h ✓
     * AFTERNOON (ends 22:00) → next day NIGHT (starts 22:00): gap = 24h ✓
     * NIGHT (ends 06:00 next day) → same day NIGHT (starts 22:00): gap = 16h ✓
   - FORBIDDEN consecutive patterns (less than 11-hour gap):
     * AFTERNOON (ends 22:00) → next day MORNING (starts 06:00): gap = 8h ✗ FORBIDDEN
     * NIGHT (ends 06:00) → same day MORNING (starts 06:00): gap = 0h ✗ FORBIDDEN
     * NIGHT (ends 06:00) → same day AFTERNOON (starts 14:00): gap = 8h ✗ FORBIDDEN
   - The SAFEST strategy: assign each staff member to the SAME shift type every day of their 6 working days.
     * A staff member working MORNINGS every day always has 16h rest between shifts ✓
     * A staff member working NIGHTS every day always has 16h rest between shifts ✓
     * A staff member working AFTERNOONS every day always has 16h rest between shifts ✓
6. Respect maxHoursPerWeek: no staff member can exceed 48 total hours in the week (6 days × 8h = 48h, exactly at the limit — this is fine).
7. Respect maxHoursPerDay: no staff member works more than 9 hours in a single day.
8. Spread-over: the span from first shift start to last shift end on any single calendar day must not exceed 10.5 hours per person.
9. DOCTOR COVERAGE: At least one staff member with role 'DOCTOR' must be assigned to each of the 21 shift slots.
   - With multiple staff per slot, assign both doctors and nurses to the same slot.
10. Distribute the 6 working days fairly — stagger days off so not all staff are off on the same day.
11. Every shift's startTime/endTime must be ISO-8601 datetime strings consistent with the week_start_date.
12. Set isHoliday to true if the shift's date is a regional holiday, false otherwise.

PREFERRED STRATEGY (avoids all MIN_REST violations):
- Divide staff into 3 groups by shift type: MORNING workers, AFTERNOON workers, NIGHT workers.
- Each group works their shift type all 6 of their working days.
- Assign multiple staff from each group to every slot of their shift type.
- Stagger days off so every shift slot has at least 1 doctor and sufficient coverage.

Produce all shift assignments (staffId, startTime, endTime, shiftType, isHoliday).
Every staff member must appear in exactly 6 assignment records (one per working day).
If a slot cannot be filled without violating a constraint (e.g. holiday), omit it and note the reason.
"""




async def generate_roster_node(state: Dict) -> Dict:
    try:
        logger.info("Generating roster for facility %s", state.get("facility_id"))

        generated_shifts = _deterministic_shift_plan(state)

        state['generated_shifts'] = generated_shifts
        state['status'] = 'generated'
        logger.info(
            "Generated %s shifts across %s staff and %s shift groups",
            len(generated_shifts),
            len(state.get("staff_availability", [])),
            len([group for group in _build_shift_groups(state.get("staff_availability", [])).values() if group]),
        )
        return state

    except Exception as e:
        logger.error(f"Error in generate_roster_node: {e}")
        state['error'] = f"Generation error: {str(e)}"
        state['status'] = 'generation_failed'
        return state


def check_compliance_node(state: Dict) -> Dict:
    try:
        logger.info("Checking compliance for generated roster")

        compliance_issues = []
        labor_laws = state['labor_law_constraints']
        generated_shifts = state.get('generated_shifts', [])

        max_hours_per_week = labor_laws.get('maxHoursPerWeek', 48)
        max_hours_per_day = labor_laws.get('maxHoursPerDay', 9)
        min_rest_hours = labor_laws.get('minRestHoursBetweenShifts', 11)
        max_consecutive_days = labor_laws.get('maxConsecutiveDays', 6)
        max_spread_over = labor_laws.get('maxSpreadOver', 10.5)

        staff_hours = {}
        staff_shifts_by_date = {}

        for shift in generated_shifts:
            staff_id = shift['staffId']
            start_time = datetime.fromisoformat(shift['startTime'])
            end_time = datetime.fromisoformat(shift['endTime'])

            hours = (end_time - start_time).total_seconds() / 3600
            if hours <= 0:
                # The slot table gives NIGHT an explicit next-day end, so a non-positive duration
                # means the model ignored it. Report that rather than quietly adding 24 hours and
                # turning a malformed shift into a plausible-looking 8-hour one.
                compliance_issues.append({
                    'type': 'MALFORMED_SHIFT',
                    'severity': 'ERROR',
                    'message': (
                        f"Staff {staff_id} has a shift ending at or before it starts "
                        f"({shift['startTime']} to {shift['endTime']}); the shift times do not "
                        f"match any valid slot"
                    ),
                    'affectedStaffIds': [staff_id]
                })
                continue

            if staff_id not in staff_hours:
                staff_hours[staff_id] = 0
                staff_shifts_by_date[staff_id] = []

            staff_hours[staff_id] += hours
            staff_shifts_by_date[staff_id].append({
                'date': start_time.date(),
                'start': start_time,
                'end': end_time,
                'shiftType': shift.get('shiftType', '')
            })

        # Check maximum weekly hours
        for staff_id, total_hours in staff_hours.items():
            if total_hours > max_hours_per_week:
                compliance_issues.append({
                    'type': 'MAX_HOURS_EXCEEDED',
                    'severity': 'ERROR',
                    'message': f'Staff {staff_id} assigned {total_hours:.1f} hours, exceeds maximum {max_hours_per_week} hours per week',
                    'affectedStaffIds': [staff_id]
                })

        for staff_id, shifts in staff_shifts_by_date.items():
            sorted_shifts = sorted(shifts, key=lambda x: x['start'])

            # Check rest hours between shifts
            for i in range(len(sorted_shifts) - 1):
                current_end = sorted_shifts[i]['end']
                next_start = sorted_shifts[i + 1]['start']
                rest_hours = (next_start - current_end).total_seconds() / 3600

                if rest_hours < min_rest_hours:
                    compliance_issues.append({
                        'type': 'INSUFFICIENT_REST',
                        'severity': 'ERROR',
                        'message': f'Staff {staff_id} has only {rest_hours:.1f} hours rest between shifts, minimum required is {min_rest_hours} hours',
                        'affectedStaffIds': [staff_id]
                    })

            # Check consecutive days
            unique_dates = sorted(set(s['date'] for s in shifts))
            consecutive_days = 1
            max_consecutive = 1

            for i in range(len(unique_dates) - 1):
                if (unique_dates[i + 1] - unique_dates[i]).days == 1:
                    consecutive_days += 1
                    max_consecutive = max(max_consecutive, consecutive_days)
                else:
                    consecutive_days = 1

            if max_consecutive > max_consecutive_days:
                compliance_issues.append({
                    'type': 'MAX_CONSECUTIVE_DAYS_EXCEEDED',
                    'severity': 'ERROR',
                    'message': f'Staff {staff_id} assigned {max_consecutive} consecutive days, exceeds maximum {max_consecutive_days} days',
                    'affectedStaffIds': [staff_id]
                })

            # Check weekly off (at least 1 day off out of 7)
            if len(unique_dates) >= 7:
                compliance_issues.append({
                    'type': 'WEEKLY_OFF_VIOLATED',
                    'severity': 'ERROR',
                    'message': f'Staff {staff_id} works all 7 days of the week; must have at least 1 day weekly off (24 consecutive hours)',
                    'affectedStaffIds': [staff_id]
                })

            # Check maximum spread-over
            shifts_by_day = {}
            for s in shifts:
                d = s['date']
                if d not in shifts_by_day:
                    shifts_by_day[d] = []
                shifts_by_day[d].append(s)

            for date_key, day_shifts in shifts_by_day.items():
                if len(day_shifts) > 1:
                    min_start = min(s['start'] for s in day_shifts)
                    max_end = max(s['end'] for s in day_shifts)
                    spread_hours = (max_end - min_start).total_seconds() / 3600
                    if spread_hours < 0:
                        spread_hours += 24
                    if spread_hours > max_spread_over:
                        compliance_issues.append({
                            'type': 'MAX_SPREAD_OVER_EXCEEDED',
                            'severity': 'ERROR',
                            'message': f'Staff {staff_id} exceeds maximum spread-over of {max_spread_over} hours on {date_key} (spread-over: {spread_hours:.1f} hours)',
                            'affectedStaffIds': [staff_id]
                        })

        # Check maximum hours per day
        staff_daily_hours = {}
        for shift in generated_shifts:
            staff_id = shift['staffId']
            start_time = datetime.fromisoformat(shift['startTime'])
            end_time = datetime.fromisoformat(shift['endTime'])
            hours = (end_time - start_time).total_seconds() / 3600
            if hours < 0:
                hours += 24
            date_key = start_time.date()
            if staff_id not in staff_daily_hours:
                staff_daily_hours[staff_id] = {}
            staff_daily_hours[staff_id][date_key] = staff_daily_hours[staff_id].get(date_key, 0.0) + hours

        for staff_id, daily_map in staff_daily_hours.items():
            for date_key, hours in daily_map.items():
                if hours > max_hours_per_day:
                    compliance_issues.append({
                        'type': 'MAX_DAILY_HOURS_EXCEEDED',
                        'severity': 'ERROR',
                        'message': f'Staff {staff_id} assigned {hours:.1f} hours on {date_key}, exceeds maximum {max_hours_per_day} hours per day',
                        'affectedStaffIds': [staff_id]
                    })

        # Check doctor coverage operational warning
        staff_roles = {s['staffId']: s.get('role', '') for s in state.get('staff_availability', [])}
        try:
            week_start = datetime.fromisoformat(state['week_start_date']).date()
            for day_offset in range(7):
                current_date = week_start + timedelta(days=day_offset)
                for shift_type in ["MORNING", "AFTERNOON", "NIGHT"]:
                    slot_shifts = [
                        s for s in generated_shifts
                        if datetime.fromisoformat(s['startTime']).date() == current_date and
                        s['shiftType'].upper() == shift_type
                    ]
                    has_doctor = any(staff_roles.get(s['staffId'], '').upper() == 'DOCTOR' for s in slot_shifts)
                    if not has_doctor:
                        compliance_issues.append({
                            'type': 'DOCTOR_COVERAGE_GAP',
                            'severity': 'WARNING',
                            'message': f'Operational Rule: No Doctor scheduled on {shift_type} shift of {current_date}',
                            'affectedStaffIds': []
                        })
        except Exception as e:
            logger.warning(f"Failed to check doctor coverage: {e}")

        state['compliance_issues'] = compliance_issues
        error_count = sum(1 for issue in compliance_issues if issue['severity'] == 'ERROR')
        state['compliance_passed'] = error_count == 0
        state['status'] = 'compliance_checked'
        logger.info(f"Compliance check complete: {len(compliance_issues)} issues found")
        return state

    except Exception as e:
        logger.error(f"Error in check_compliance_node: {e}")
        state['error'] = f"Compliance check error: {str(e)}"
        state['status'] = 'compliance_check_failed'
        state['compliance_passed'] = False
        return state


def optimize_coverage_node(state: Dict) -> Dict:
    try:
        logger.info("Optimizing coverage and generating AI suggestions")

        ai_suggestions = []
        generated_shifts = state.get('generated_shifts', [])
        regional_holidays = state.get('regional_holidays', [])
        target_staff_per_slot = _target_staff_per_slot(state)

        shifts_by_date_type = {}
        for shift in generated_shifts:
            start_time = datetime.fromisoformat(shift['startTime'])
            date_key = start_time.date()
            shift_type = shift['shiftType']

            key = (date_key, shift_type)
            if key not in shifts_by_date_type:
                shifts_by_date_type[key] = []
            shifts_by_date_type[key].append(shift)

        coverage_gaps = False
        for (date_key, shift_type), shifts in shifts_by_date_type.items():
            if len(shifts) < target_staff_per_slot:
                coverage_gaps = True
                ai_suggestions.append({
                    'type': 'COVERAGE_GAP',
                    'message': f'Low coverage on {date_key} for {shift_type} shift: only {len(shifts)} staff assigned (target: {target_staff_per_slot}). Consider adding more staff.',
                    'affectedStaffIds': [s['staffId'] for s in shifts]
                })
        
        if not coverage_gaps and shifts_by_date_type:
            staff_count = len(state.get('staff_availability', []) or [])
            max_hours = state.get('labor_law_constraints', {}).get('maxHoursPerWeek')
            shifts_per_staff, capacity = compute_capacity(staff_count, max_hours)
            if capacity is not None:
                # Worth surfacing once: the limit is headcount, not the schedule.
                ai_suggestions.append({
                    'type': 'AT_CAPACITY',
                    'message': (
                        f'All {staff_count} staff are scheduled to their maximum weekly hours '
                        f'({capacity} shifts total). Coverage cannot be increased without more staff.'
                    ),
                    'affectedStaffIds': []
                })

        staff_shift_counts = {}
        for shift in generated_shifts:
            staff_id = shift['staffId']
            staff_shift_counts[staff_id] = staff_shift_counts.get(staff_id, 0) + 1

        if staff_shift_counts:
            avg_shifts = sum(staff_shift_counts.values()) / len(staff_shift_counts)
            for staff_id, count in staff_shift_counts.items():
                if count > avg_shifts * 1.5:
                    ai_suggestions.append({
                        'type': 'WORKLOAD_IMBALANCE',
                        'message': f'Staff {staff_id} assigned {count} shifts, significantly above average ({avg_shifts:.1f}). Consider redistributing workload.',
                        'affectedStaffIds': [staff_id]
                    })

        state['ai_suggestions'] = ai_suggestions
        state['status'] = 'optimized'
        logger.info(f"Generated {len(ai_suggestions)} AI suggestions")
        return state

    except Exception as e:
        logger.error(f"Error in optimize_coverage_node: {e}")
        state['error'] = f"Optimization error: {str(e)}"
        state['status'] = 'optimization_failed'
        return state


def format_response_node(state: Dict) -> Dict:
    try:
        logger.info("Formatting final response")

        holiday_warnings = []
        regional_holidays = state.get('regional_holidays', [])
        generated_shifts = state.get('generated_shifts', [])

        for holiday in regional_holidays:
            holiday_date = datetime.fromisoformat(holiday['date']).date()
            holiday_name = holiday['name']

            holiday_shifts = [
                s for s in generated_shifts
                if datetime.fromisoformat(s['startTime']).date() == holiday_date
            ]

            # A holiday with nothing assigned is the instructed outcome, not a gap: the prompt tells
            # the model to leave holidays blank unless someone opted in. Only partial coverage
            # (some slots filled, some not) is genuinely worth flagging.
            if len(holiday_shifts) == 0:
                holiday_warnings.append({
                    'date': holiday['date'],
                    'holidayName': holiday_name,
                    'message': f'{holiday_name}: left unstaffed, no staff opted in',
                    'insufficientCoverage': False
                })
            elif len(holiday_shifts) < 3:
                holiday_warnings.append({
                    'date': holiday['date'],
                    'holidayName': holiday_name,
                    'message': f'Partial coverage on {holiday_name}: only {len(holiday_shifts)} of 3 shifts assigned',
                    'insufficientCoverage': True
                })
            else:
                holiday_warnings.append({
                    'date': holiday['date'],
                    'holidayName': holiday_name,
                    'message': f'{holiday_name}: {len(holiday_shifts)} shifts assigned',
                    'insufficientCoverage': False
                })

        state['holiday_warnings'] = holiday_warnings

        if state.get('compliance_passed', False):
            state['status'] = 'success'
        else:
            error_issues = [
                issue for issue in state.get('compliance_issues', [])
                if issue['severity'] == 'ERROR'
            ]
            if error_issues:
                state['status'] = 'compliance_failed'
                state['error'] = 'Roster generation failed: compliance errors detected'

        logger.info(f"Response formatted with status: {state['status']}")
        return state

    except Exception as e:
        logger.error(f"Error in format_response_node: {e}")
        state['error'] = f"Response formatting error: {str(e)}"
        state['status'] = 'formatting_failed'
        return state
