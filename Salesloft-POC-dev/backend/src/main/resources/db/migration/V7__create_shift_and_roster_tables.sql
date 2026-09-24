CREATE TABLE IF NOT EXISTS weekly_rosters (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    week_start_date DATE NOT NULL,
    week_end_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    generated_at TIMESTAMP DEFAULT NOW(),
    generated_by BIGINT,
    published_at TIMESTAMP,
    published_by BIGINT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    version BIGINT DEFAULT 1
);

CREATE INDEX IF NOT EXISTS idx_weekly_rosters_facility_week ON weekly_rosters(facility_id, week_start_date);

CREATE TABLE IF NOT EXISTS shift_assignments (
    id BIGSERIAL PRIMARY KEY,
    weekly_roster_id BIGINT REFERENCES weekly_rosters(id) ON DELETE CASCADE,
    facility_id BIGINT NOT NULL,
    staff_id BIGINT NOT NULL REFERENCES staff(id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    shift_type VARCHAR(50) NOT NULL DEFAULT 'DAY',
    status VARCHAR(50) NOT NULL DEFAULT 'SCHEDULED',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by BIGINT,
    updated_by BIGINT
);

CREATE INDEX IF NOT EXISTS idx_shift_assignments_staff_time ON shift_assignments(staff_id, start_time, end_time);
CREATE INDEX IF NOT EXISTS idx_shift_assignments_facility ON shift_assignments(facility_id);
