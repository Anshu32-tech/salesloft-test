CREATE TABLE IF NOT EXISTS shift_change_requests (
    id BIGSERIAL PRIMARY KEY,
    shift_id BIGINT NOT NULL,
    staff_id BIGINT NOT NULL REFERENCES staff(id),
    request_type VARCHAR(50) NOT NULL,
    reason TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    target_staff_id BIGINT REFERENCES staff(id),
    decision_by BIGINT,
    decision_reason TEXT,
    decision_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_shift_change_requests_staff ON shift_change_requests(staff_id);
CREATE INDEX IF NOT EXISTS idx_shift_change_requests_status ON shift_change_requests(status);
