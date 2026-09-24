CREATE TABLE IF NOT EXISTS holiday_calendar (
    id BIGSERIAL PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    date DATE NOT NULL,
    name VARCHAR(255) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_holiday_calendar_facility_date
    ON holiday_calendar(facility_id, date);
