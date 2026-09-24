ALTER TABLE roster_ai_suggestions
    ADD COLUMN IF NOT EXISTS suggestion_type VARCHAR(100);

ALTER TABLE roster_ai_suggestions
    ADD COLUMN IF NOT EXISTS message TEXT;
