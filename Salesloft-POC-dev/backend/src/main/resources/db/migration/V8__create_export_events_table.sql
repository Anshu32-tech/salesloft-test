CREATE TABLE IF NOT EXISTS export_events (
    id BIGSERIAL PRIMARY KEY,
    roster_id BIGINT NOT NULL,
    actor_id VARCHAR(255) NOT NULL,
    export_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    file_size_bytes BIGINT,
    row_count INTEGER,
    status VARCHAR(50) NOT NULL,
    error_message TEXT
);

CREATE INDEX IF NOT EXISTS idx_export_events_roster_id ON export_events(roster_id);
CREATE INDEX IF NOT EXISTS idx_export_events_actor_id ON export_events(actor_id);
CREATE INDEX IF NOT EXISTS idx_export_events_timestamp ON export_events(export_timestamp);
