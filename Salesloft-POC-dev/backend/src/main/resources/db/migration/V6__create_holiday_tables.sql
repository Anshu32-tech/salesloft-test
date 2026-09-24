CREATE TABLE IF NOT EXISTS holiday_entries (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date DATE NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,
    region VARCHAR(100) NOT NULL,
    facility_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    CONSTRAINT chk_effective_dates CHECK (effective_to IS NULL OR effective_to >= effective_from),
    CONSTRAINT uq_holiday_entry UNIQUE (facility_id, region, date, effective_from)
);

CREATE INDEX IF NOT EXISTS idx_holiday_region_facility_date 
    ON holiday_entries(region, facility_id, date);

CREATE INDEX IF NOT EXISTS idx_holiday_effective_dates 
    ON holiday_entries(effective_from, effective_to);

CREATE TABLE IF NOT EXISTS audit_events (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT,
    action VARCHAR(50),
    action_type VARCHAR(50),
    actor VARCHAR(255),
    actor_id VARCHAR(255),
    actor_user_id BIGINT,
    facility_context BIGINT,
    timestamp TIMESTAMP NOT NULL DEFAULT NOW(),
    changes JSONB,
    metadata JSONB,
    before_summary TEXT,
    after_summary TEXT,
    context_facility_id BIGINT,
    context_roster_week VARCHAR(50),
    context_correlation_id VARCHAR(100),
    result_status VARCHAR(20) DEFAULT 'SUCCESS'
);

CREATE INDEX IF NOT EXISTS idx_audit_entity 
    ON audit_events(entity_type, entity_id);

CREATE INDEX IF NOT EXISTS idx_audit_timestamp 
    ON audit_events(timestamp);


