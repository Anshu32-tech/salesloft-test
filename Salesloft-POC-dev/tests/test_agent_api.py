from datetime import date, datetime

from agents.roster_generation.tools import (
    SHIFT_TYPES,
    DAYS_IN_WEEK,
    build_slots,
    build_slot_index as _build_slot_index,
)


def test_slot_index_covers_every_shift_of_the_week():
    slots = _build_slot_index('2026-07-27')

    assert len(slots) == DAYS_IN_WEEK * len(SHIFT_TYPES) == 21
    # Ids must be unique so an unfilled slot can be told apart from a filled one.
    assert len(set(slots.values())) == 21
    assert sorted(slots.values()) == list(range(1, 22))


def test_slot_ids_are_derived_from_the_slot_not_the_emission_order():
    slots = _build_slot_index('2026-07-27')

    # Monday (week start) holds the first three ids, in shift-window order.
    assert slots[(date(2026, 7, 27), 'MORNING')] == 1
    assert slots[(date(2026, 7, 27), 'AFTERNOON')] == 2
    assert slots[(date(2026, 7, 27), 'NIGHT')] == 3
    # Tuesday continues from there, and Sunday night closes the week.
    assert slots[(date(2026, 7, 28), 'MORNING')] == 4
    assert slots[(date(2026, 8, 2), 'NIGHT')] == 21


def test_slot_index_is_empty_for_an_unparseable_week_start():
    assert _build_slot_index('not-a-date') == {}
    assert _build_slot_index('') == {}
    assert _build_slot_index(None) == {}


def _unfilled_for(week_start, filled):
    """Mirrors the unfilled-shift diff performed in the generate_roster endpoint."""
    slots = _build_slot_index(week_start)
    return [
        {'shift_id': slot_id, 'date': slot_date.isoformat(), 'shift_type': shift_type}
        for (slot_date, shift_type), slot_id in sorted(slots.items(), key=lambda item: item[1])
        if (slot_date, shift_type) not in filled
    ]


def test_unfilled_shifts_reports_every_slot_the_agent_did_not_cover():
    filled = {
        (date(2026, 7, 27), 'MORNING'),
        (date(2026, 7, 28), 'AFTERNOON'),
    }

    unfilled = _unfilled_for('2026-07-27', filled)

    assert len(unfilled) == 19
    assert {'shift_id': 2, 'date': '2026-07-27', 'shift_type': 'AFTERNOON'} in unfilled
    # Slots the agent did fill must not be reported as gaps.
    assert all(u['shift_id'] not in (1, 5) for u in unfilled)


def test_unfilled_shifts_is_empty_when_the_whole_week_is_covered():
    slots = _build_slot_index('2026-07-27')

    assert _unfilled_for('2026-07-27', set(slots.keys())) == []


def test_build_slots_datetimes_resolve_back_to_the_same_slot_ids():
    """The invariant that makes handing precomputed datetimes to the model safe.

    If a shift copies start_time/end_time verbatim from build_slots, parsing it the way the
    endpoint does must land on that slot's id - otherwise it would emit shift_id: None.
    """
    index = _build_slot_index('2026-07-27')

    for slot in build_slots('2026-07-27'):
        parsed = datetime.fromisoformat(slot['start_time'])
        assert index[(parsed.date(), slot['shift_type'])] == slot['slot_id']


def test_night_shifts_end_on_the_following_day():
    slots = {s['slot_id']: s for s in build_slots('2026-07-27')}

    night = slots[3]
    assert night['shift_type'] == 'NIGHT'
    assert night['start_time'] == '2026-07-27T22:00:00'
    # The end rolling to the 28th is what the old prose prompt left ambiguous.
    assert night['end_time'] == '2026-07-28T06:00:00'

    morning = slots[1]
    assert (morning['start_time'], morning['end_time']) == ('2026-07-27T06:00:00', '2026-07-27T14:00:00')


def test_build_slots_is_empty_for_an_unparseable_week_start():
    assert build_slots('not-a-date') == []
    assert build_slots(None) == []
