-- =====================================================================================
-- LINK LOGIN ACCOUNTS TO STAFF RECORDS
-- =====================================================================================
-- users and staff_members were previously unrelated tables. The only bridge between them
-- was a native query matching staff_members.name against users.username, with a fallback
-- on coincidental primary-key equality. Neither holds for staff created through the
-- manager portal, so "My Schedule" failed with "user is not associated with a staff
-- member" for essentially every real staff member.
--
-- This adds a real, explicit foreign key so the association is stored rather than guessed.
-- =====================================================================================

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS staff_id BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_users_staff_member'
    ) THEN
        ALTER TABLE users
            ADD CONSTRAINT fk_users_staff_member
            FOREIGN KEY (staff_id) REFERENCES staff_members(id) ON DELETE SET NULL;
    END IF;
END $$;

-- A staff record represents one person, so it can back at most one login account.
CREATE UNIQUE INDEX IF NOT EXISTS idx_users_staff_id ON users(staff_id) WHERE staff_id IS NOT NULL;

-- Backfill the association that the old query used to infer. Only link where a single
-- unambiguous match exists within the user's own facility, so a name collision across
-- facilities can't silently attach the wrong schedule to an account.
UPDATE users u
SET staff_id = s.id
FROM staff_members s
JOIN facility_user_scopes fus ON fus.facility_id = s.facility_id
WHERE u.staff_id IS NULL
  AND fus.user_id = u.id
  AND LOWER(s.name) = LOWER(u.username)
  AND NOT EXISTS (
      SELECT 1 FROM staff_members s2
      WHERE s2.facility_id = s.facility_id
        AND LOWER(s2.name) = LOWER(u.username)
        AND s2.id <> s.id
  )
  AND NOT EXISTS (
      SELECT 1 FROM users u2 WHERE u2.staff_id = s.id
  );
