-- The Staff Management feature writes to staff_members, but shift_assignments,
-- roster_assignments, assignments, and shift_change_requests were built against
-- an unrelated, never-populated "staff" table. Repoint their FKs so staff created
-- via the app are actually visible to shift/roster assignment.

ALTER TABLE shift_assignments DROP CONSTRAINT shift_assignments_staff_id_fkey;
ALTER TABLE shift_assignments ADD CONSTRAINT shift_assignments_staff_id_fkey
    FOREIGN KEY (staff_id) REFERENCES staff_members(id);

ALTER TABLE roster_assignments DROP CONSTRAINT roster_assignments_staff_id_fkey;
ALTER TABLE roster_assignments ADD CONSTRAINT roster_assignments_staff_id_fkey
    FOREIGN KEY (staff_id) REFERENCES staff_members(id);

ALTER TABLE assignments DROP CONSTRAINT assignments_staff_id_fkey;
ALTER TABLE assignments ADD CONSTRAINT assignments_staff_id_fkey
    FOREIGN KEY (staff_id) REFERENCES staff_members(id);

ALTER TABLE shift_change_requests DROP CONSTRAINT shift_change_requests_staff_id_fkey;
ALTER TABLE shift_change_requests ADD CONSTRAINT shift_change_requests_staff_id_fkey
    FOREIGN KEY (staff_id) REFERENCES staff_members(id);

ALTER TABLE shift_change_requests DROP CONSTRAINT shift_change_requests_target_staff_id_fkey;
ALTER TABLE shift_change_requests ADD CONSTRAINT shift_change_requests_target_staff_id_fkey
    FOREIGN KEY (target_staff_id) REFERENCES staff_members(id);
