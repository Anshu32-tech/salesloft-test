CREATE TABLE IF NOT EXISTS labor_law_rules (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    region VARCHAR(100) NOT NULL,
    effective_date DATE NOT NULL,
    rule_type VARCHAR(100) NOT NULL,
    rule_value TEXT NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP,
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_labor_law_lookup ON labor_law_rules(facility_id, region, effective_date);
