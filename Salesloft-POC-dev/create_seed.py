import random
from datetime import datetime, timedelta

def get_random_date():
    start = datetime(2026, 7, 1)
    end = datetime(2026, 8, 30)
    return start + timedelta(days=random.randint(0, (end - start).days))

sql = []

# Insert Staff Members
for i in range(1, 21):
    sql.append(f"INSERT INTO staff_members (id, facility_id, name, role, contract_hours, employment_status, is_active, contact) VALUES ({i}, 100, 'Staff User {i}', 'NURSE', 40, 'FULL_TIME', true, 'staff{i}@example.com') ON CONFLICT (id) DO NOTHING;")
sql.append("SELECT setval('staff_members_id_seq', (SELECT MAX(id) FROM staff_members));")

# Insert Rosters
for i in range(1, 21):
    week_start = (datetime(2026, 7, 27) + timedelta(days=7*(i-1))).strftime('%Y-%m-%d')
    sql.append(f"INSERT INTO rosters (id, facility_id, week_start_date, status) VALUES ({i}, 100, '{week_start}', 'PUBLISHED') ON CONFLICT (id) DO NOTHING;")
sql.append("SELECT setval('rosters_id_seq', (SELECT MAX(id) FROM rosters));")

# Insert Weekly Roster
for i in range(1, 21):
    week_start = (datetime(2026, 7, 27) + timedelta(days=7*(i-1))).strftime('%Y-%m-%d')
    week_end = (datetime(2026, 7, 27) + timedelta(days=7*(i-1) + 6)).strftime('%Y-%m-%d')
    sql.append(f"INSERT INTO weekly_rosters (id, facility_id, week_start_date, week_end_date, status) VALUES ({i}, 100, '{week_start}', '{week_end}', 'PUBLISHED') ON CONFLICT (id) DO NOTHING;")
sql.append("SELECT setval('weekly_rosters_id_seq', (SELECT MAX(id) FROM weekly_rosters));")

# Insert Roster Assignments
for i in range(1, 30):
    date = get_random_date().strftime('%Y-%m-%d')
    sql.append(f"INSERT INTO roster_assignments (id, roster_id, staff_id, shift_type, assignment_date, start_time, end_time) VALUES ({i}, {random.randint(1, 20)}, {random.randint(1,20)}, 'DAY', '{date}', '{date} 09:00:00', '{date} 17:00:00') ON CONFLICT (id) DO NOTHING;")
sql.append("SELECT setval('roster_assignments_id_seq', (SELECT MAX(id) FROM roster_assignments));")

# Insert Shift Change Requests
statuses = ['PENDING', 'APPROVED', 'REJECTED']
for i in range(1, 31):
    status = random.choice(statuses)
    staff = random.randint(1,5)
    shift = random.randint(1,19)
    submitted = (datetime(2026,7,30) - timedelta(days=random.randint(1,10))).strftime('%Y-%m-%d %H:%M:%S')
    sql.append(f"INSERT INTO shift_change_request (id, shift_id, staff_id, reason, requested_change_details, status, submitted_at) VALUES ({i}, {shift}, {staff}, 'Need to swap shift due to personal reasons {i}', 'Swap with another day', '{status}', '{submitted}') ON CONFLICT (id) DO NOTHING;")
sql.append("SELECT setval('shift_change_request_id_seq', (SELECT MAX(id) FROM shift_change_request));")

# Insert Audit Events
for i in range(1, 31):
    action = random.choice(['SHIFT_CHANGE_REQUEST_CREATED', 'SHIFT_CHANGE_REQUEST_APPROVED', 'SHIFT_CHANGE_REQUEST_REJECTED'])
    date = (datetime(2026,7,30) - timedelta(days=random.randint(1,10))).strftime('%Y-%m-%dT%H:%M:%SZ')
    sql.append(f"INSERT INTO audit_events (id, action_type, entity_type, entity_id, actor_id, context_facility_id, timestamp) VALUES ({i}, '{action}', 'SHIFT_CHANGE_REQUEST', {i}, 'staff1', 100, '{date}') ON CONFLICT (id) DO NOTHING;")
sql.append("SELECT setval('audit_events_id_seq', (SELECT MAX(id) FROM audit_events));")

try:
    with open('seed_dummy_data.sql', 'w') as f:
        f.write('\n'.join(sql))
    print('Generated seed_dummy_data.sql')
except OSError as exc:
    print(f'Failed to generate seed_dummy_data.sql: {exc}')
