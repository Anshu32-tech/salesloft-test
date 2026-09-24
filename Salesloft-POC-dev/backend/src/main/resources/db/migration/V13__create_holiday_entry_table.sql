CREATE TABLE IF NOT EXISTS holiday_entry (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT,
    region VARCHAR(100),
    holiday_date DATE NOT NULL,
    holiday_name VARCHAR(255) NOT NULL,
    holiday_type VARCHAR(50),
    created_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_holiday_entry_facility_date
    ON holiday_entry(facility_id, holiday_date);
