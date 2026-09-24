-- persistAiGeneratedDraftRoster (RosterService) saves AI-generated rosters into
-- weekly_rosters, but roster_assignments.roster_id still pointed at the legacy,
-- unrelated "rosters" table. Every AI-generated assignment insert violated this
-- FK and rolled back the whole draft (roster row included), so nothing persisted
-- even though the LLM generation itself succeeded. Repoint to weekly_rosters(id).

ALTER TABLE roster_assignments DROP CONSTRAINT roster_assignments_roster_id_fkey;
ALTER TABLE roster_assignments ADD CONSTRAINT roster_assignments_roster_id_fkey
    FOREIGN KEY (roster_id) REFERENCES weekly_rosters(id) ON DELETE CASCADE;
