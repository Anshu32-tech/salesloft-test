-- RosterAssignment.startTime/endTime are mapped as java.time.LocalTime, but this
-- table's start_time/end_time columns were created as TIMESTAMP. Every AI-generated
-- and manually-saved assignment insert failed with:
--   ERROR: invalid input syntax for type timestamp: "14:00:00+00"
-- Align the column types with the entity (TIME, no date component).

ALTER TABLE roster_assignments
    ALTER COLUMN start_time TYPE TIME USING start_time::time,
    ALTER COLUMN end_time TYPE TIME USING end_time::time;
