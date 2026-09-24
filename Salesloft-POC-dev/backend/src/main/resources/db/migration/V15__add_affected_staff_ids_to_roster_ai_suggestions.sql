ALTER TABLE roster_ai_suggestions
    ADD COLUMN IF NOT EXISTS affected_staff_ids BIGINT[];
