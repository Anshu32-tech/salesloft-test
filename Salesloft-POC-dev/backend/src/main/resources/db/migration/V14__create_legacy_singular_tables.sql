CREATE TABLE IF NOT EXISTS staff_members (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    availability JSONB,
    contract_hours DOUBLE PRECISION,
    employment_status VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    contact VARCHAR(255) NOT NULL,
    version BIGINT
);

CREATE TABLE IF NOT EXISTS staff_skills (
    staff_id BIGINT NOT NULL REFERENCES staff_members(id) ON DELETE CASCADE,
    skill VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS schedule (
    schedule_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    shift_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    facility_id BIGINT
);

CREATE TABLE IF NOT EXISTS shift_request (
    request_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    request_type VARCHAR(255) NOT NULL,
    requested_date DATE NOT NULL,
    status VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    facility_id BIGINT,
    reason VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS shift_change_request (
    id BIGSERIAL PRIMARY KEY,
    shift_id BIGINT NOT NULL,
    staff_id BIGINT NOT NULL,
    reason TEXT NOT NULL,
    requested_change_details TEXT,
    status VARCHAR(50) NOT NULL,
    submitted_at TIMESTAMP NOT NULL,
    reviewed_at TIMESTAMP,
    reviewed_by BIGINT,
    approved_by_manager_id BIGINT,
    rejected_by_manager_id BIGINT,
    decision_notes TEXT,
    approved_at TIMESTAMP,
    rejected_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS labor_law_rule (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT,
    region VARCHAR(100),
    rule_code VARCHAR(100) NOT NULL,
    rule_description TEXT NOT NULL,
    effective_date DATE NOT NULL,
    end_date DATE,
    rule_parameters TEXT,
    created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS roster_shifts (
    id BIGSERIAL PRIMARY KEY,
    roster_id BIGINT NOT NULL,
    staff_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    shift_type VARCHAR(50) NOT NULL,
    is_holiday BOOLEAN DEFAULT FALSE,
    is_manual_override BOOLEAN DEFAULT FALSE
);
