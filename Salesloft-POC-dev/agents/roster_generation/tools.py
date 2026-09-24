import os
import logging
from datetime import datetime, timedelta, time
from typing import Any, List, Dict
import httpx

logger = logging.getLogger(__name__)

# The roster is planned against a fixed grid of 7 days x 3 shifts. These are the single source of
# truth for that grid: the prompt enumerates it, api.py numbers slots from it, and
# optimize_coverage_node grades coverage against REQUIRED_STAFF_PER_SLOT. Keeping them together is
# what stops the prompt's description and the slot numbering from drifting apart.
SHIFT_TYPES = ("MORNING", "AFTERNOON", "NIGHT")
DAYS_IN_WEEK = 7
REQUIRED_STAFF_PER_SLOT = 2
# All three windows are the same length; the prompt uses this to derive a per-person shift budget
# from maxHoursPerWeek.
SHIFT_LENGTH_HOURS = 8

# start hour, end hour. NIGHT wraps past midnight, so its end lands on the following day.
SHIFT_WINDOWS = {
    "MORNING": (time(6, 0), time(14, 0)),
    "AFTERNOON": (time(14, 0), time(22, 0)),
    "NIGHT": (time(22, 0), time(6, 0)),
}


def compute_capacity(staff_count: int, max_hours_per_week) -> Any:
    """How many of the week's slots this staff pool can legally cover.

    Every shift is the same length, so maxHoursPerWeek fixes a hard per-person shift budget.
    Returns (shifts_per_staff, total_capacity), or (None, None) when it can't be derived.
    """
    if not staff_count or not max_hours_per_week:
        return None, None

    shifts_per_staff = int(max_hours_per_week // SHIFT_LENGTH_HOURS)
    return shifts_per_staff, shifts_per_staff * staff_count


def _parse_week_start(week_start_date) -> Any:
    try:
        return datetime.fromisoformat(week_start_date).date()
    except (TypeError, ValueError):
        logger.warning(f"Cannot derive shift slots from week_start_date: {week_start_date!r}")
        return None


def build_slot_index(week_start_date) -> Dict[Any, int]:
    """Map every (date, shiftType) slot in the roster week to a stable 1-based id.

    The id identifies which of the week's 21 slots a shift fills, so it stays the same regardless
    of the order the model happens to emit assignments in.
    """
    start = _parse_week_start(week_start_date)
    if start is None:
        return {}

    return {
        (start + timedelta(days=day_offset), shift_type): day_offset * len(SHIFT_TYPES) + index + 1
        for day_offset in range(DAYS_IN_WEEK)
        for index, shift_type in enumerate(SHIFT_TYPES)
    }


def build_slots(week_start_date) -> List[Dict]:
    """The same 21 slots as build_slot_index, but with fully-formed ISO-8601 datetimes.

    The model is given these verbatim rather than being asked to derive them from a week start.
    That removes date arithmetic from the model's job entirely and, critically, pins the NIGHT
    shift's end to the *next* calendar day - an ambiguity that previously produced shifts which
    could not be matched back to a slot id.
    """
    start = _parse_week_start(week_start_date)
    if start is None:
        return []

    slots = []
    for day_offset in range(DAYS_IN_WEEK):
        day = start + timedelta(days=day_offset)
        for index, shift_type in enumerate(SHIFT_TYPES):
            start_time, end_time = SHIFT_WINDOWS[shift_type]
            end_day = day + timedelta(days=1) if end_time <= start_time else day
            slots.append({
                'slot_id': day_offset * len(SHIFT_TYPES) + index + 1,
                'date': day.isoformat(),
                'day_name': day.strftime('%A'),
                'shift_type': shift_type,
                'start_time': datetime.combine(day, start_time).isoformat(),
                'end_time': datetime.combine(end_day, end_time).isoformat(),
            })
    return slots

def check_shift_overlap(existing_shifts: List[Dict], new_shift: Dict) -> bool:
    try:
        new_start = datetime.fromisoformat(new_shift['startTime'])
        new_end = datetime.fromisoformat(new_shift['endTime'])
        
        for shift in existing_shifts:
            if shift['staffId'] != new_shift['staffId']:
                continue
            
            existing_start = datetime.fromisoformat(shift['startTime'])
            existing_end = datetime.fromisoformat(shift['endTime'])
            
            if (new_start < existing_end and new_end > existing_start):
                return True
        
        return False
        
    except Exception as e:
        logger.error(f"Error checking shift overlap: {e}")
        return False

def validate_holiday_availability(staff_id: int, date: datetime, staff_availability: List[Dict], regional_holidays: List[Dict]) -> bool:
    try:
        holiday_dates = [datetime.fromisoformat(h['date']).date() for h in regional_holidays]
        
        if date.date() not in holiday_dates:
            return True
        
        for staff in staff_availability:
            if staff.get('staffId') == staff_id:
                available_dates = [datetime.fromisoformat(d).date() for d in staff.get('availableDates', [])]
                return date.date() in available_dates
        
        return False
        
    except Exception as e:
        logger.error(f"Error validating holiday availability: {e}")
        return False

def validate_labor_law_constraints(shifts: List[Dict], labor_law_constraints: Dict, staff_id: int) -> Dict:
    try:
        staff_shifts = [s for s in shifts if s['staffId'] == staff_id]
        
        total_hours = 0
        daily_hours = {}
        shifts_by_day = {}
        for shift in staff_shifts:
            start_time = datetime.fromisoformat(shift['startTime'])
            end_time = datetime.fromisoformat(shift['endTime'])
            hours = (end_time - start_time).total_seconds() / 3600
            if hours < 0:
                hours += 24
            total_hours += hours
            
            d = start_time.date()
            daily_hours[d] = daily_hours.get(d, 0.0) + hours
            if d not in shifts_by_day:
                shifts_by_day[d] = []
            shifts_by_day[d].append({
                'start': start_time,
                'end': end_time
            })
        
        # Max hours per day
        max_hours_per_day = labor_law_constraints.get('maxHoursPerDay', 9)
        for d, hours in daily_hours.items():
            if hours > max_hours_per_day:
                return {
                    'valid': False,
                    'reason': f'Total daily hours {hours:.1f} on {d} exceeds maximum {max_hours_per_day} hours'
                }

        # Max hours per week
        max_hours_per_week = labor_law_constraints.get('maxHoursPerWeek', 48)
        if total_hours > max_hours_per_week:
            return {
                'valid': False,
                'reason': f'Total hours {total_hours:.1f} exceeds maximum {max_hours_per_week} hours per week'
            }
        
        # Rest hours between shifts
        sorted_shifts = sorted(staff_shifts, key=lambda x: datetime.fromisoformat(x['startTime']))
        min_rest_hours = labor_law_constraints.get('minRestHoursBetweenShifts', 11)
        
        for i in range(len(sorted_shifts) - 1):
            current_end = datetime.fromisoformat(sorted_shifts[i]['endTime'])
            next_start = datetime.fromisoformat(sorted_shifts[i + 1]['startTime'])
            rest_hours = (next_start - current_end).total_seconds() / 3600
            
            if rest_hours < min_rest_hours:
                return {
                    'valid': False,
                    'reason': f'Rest period {rest_hours:.1f} hours is less than minimum {min_rest_hours} hours'
                }
        
        # Max consecutive days and Weekly off
        unique_dates = sorted(set(datetime.fromisoformat(s['startTime']).date() for s in staff_shifts))
        max_consecutive_days = labor_law_constraints.get('maxConsecutiveDays', 6)
        
        consecutive_days = 1
        max_consecutive = 1
        
        for i in range(len(unique_dates) - 1):
            if (unique_dates[i + 1] - unique_dates[i]).days == 1:
                consecutive_days += 1
                max_consecutive = max(max_consecutive, consecutive_days)
            else:
                consecutive_days = 1
        
        if max_consecutive > max_consecutive_days:
            return {
                'valid': False,
                'reason': f'Consecutive days {max_consecutive} exceeds maximum {max_consecutive_days} days'
            }

        if len(unique_dates) >= 7:
            return {
                'valid': False,
                'reason': 'Staff works all 7 days of the week; must have at least 1 day weekly off'
            }

        # Spread-over
        max_spread_over = labor_law_constraints.get('maxSpreadOver', 10.5)
        for date_key, day_shifts in shifts_by_day.items():
            if len(day_shifts) > 1:
                min_start = min(s['start'] for s in day_shifts)
                max_end = max(s['end'] for s in day_shifts)
                spread_hours = (max_end - min_start).total_seconds() / 3600
                if spread_hours < 0:
                    spread_hours += 24
                if spread_hours > max_spread_over:
                    return {
                        'valid': False,
                        'reason': f'Spread-over {spread_hours:.1f} hours on {date_key} exceeds maximum {max_spread_over} hours'
                    }
        
        return {'valid': True}
        
    except Exception as e:
        logger.error(f"Error validating labor law constraints: {e}")
        return {'valid': False, 'reason': f'Validation error: {str(e)}'}

async def fetch_staff_data(staff_id: int) -> Dict:
    try:
        backend_url = os.getenv('BACKEND_SERVICE_URL', 'http://localhost:8080')
        async with httpx.AsyncClient(timeout=5) as client:
            response = await client.get(f"{backend_url}/api/staff/{staff_id}")

        if response.status_code == 200:
            return response.json()
        else:
            logger.warning(f"Failed to fetch staff {staff_id}: status {response.status_code}")
            return None

    except httpx.HTTPError as e:
        logger.error(f"Error fetching staff data for {staff_id}: {e}")
        return None

async def fetch_facility_data(facility_id: int) -> Dict:
    try:
        backend_url = os.getenv('BACKEND_SERVICE_URL', 'http://localhost:8080')
        async with httpx.AsyncClient(timeout=5) as client:
            response = await client.get(f"{backend_url}/api/facilities/{facility_id}")

        if response.status_code == 200:
            return response.json()
        else:
            logger.warning(f"Failed to fetch facility {facility_id}: status {response.status_code}")
            return None

    except httpx.HTTPError as e:
        logger.error(f"Error fetching facility data for {facility_id}: {e}")
        return None