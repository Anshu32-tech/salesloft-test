-- Migration for remaining domain tables
CREATE TABLE IF NOT EXISTS compliance_check_result (
    id BIGSERIAL PRIMARY KEY,
    roster_id BIGINT NOT NULL,
    facility_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    summary TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT NOW(),
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS compliance_violation_detail (
    id BIGSERIAL PRIMARY KEY,
    check_result_id BIGINT NOT NULL REFERENCES compliance_check_result(id) ON DELETE CASCADE,
    severity VARCHAR(20) NOT NULL,
    rule_reference VARCHAR(255),
    description TEXT NOT NULL,
    affected_assignment_ids TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS request_decision_history (
    id BIGSERIAL PRIMARY KEY,
    shift_change_request_id BIGINT NOT NULL,
    decision VARCHAR(50) NOT NULL,
    decided_by BIGINT,
    decided_at TIMESTAMP NOT NULL DEFAULT NOW(),
    notes TEXT
);

CREATE TABLE IF NOT EXISTS roster_status_history (
    history_id BIGSERIAL PRIMARY KEY,
    roster_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT NOW(),
    changed_by BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS shift_templates (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    required_role VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS shift_template_skills (
    shift_template_id BIGINT NOT NULL REFERENCES shift_templates(id) ON DELETE CASCADE,
    skill VARCHAR(100) NOT NULL
);
