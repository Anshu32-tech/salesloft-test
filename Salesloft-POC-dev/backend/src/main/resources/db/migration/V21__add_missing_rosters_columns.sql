-- com.vis.model.Roster (table "rosters") has always expected generated_at,
-- generated_by, langgraph_request_payload and langgraph_response_payload, but
-- V9 never created these columns. Any query through RosterRepository (used as
-- the AI-generated-roster fallback in RosterService.getRosterByWeek) fails with
-- "column r1_0.generated_at does not exist", which surfaces as the weekly
-- roster page failing to load / showing no roster at all.

ALTER TABLE rosters
    ADD COLUMN IF NOT EXISTS generated_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS generated_by BIGINT,
    ADD COLUMN IF NOT EXISTS langgraph_request_payload JSONB,
    ADD COLUMN IF NOT EXISTS langgraph_response_payload JSONB;
