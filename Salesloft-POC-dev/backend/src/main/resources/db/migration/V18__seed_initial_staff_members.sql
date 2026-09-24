-- =====================================================================================
-- SEED INITIAL STAFF MEMBERS FOR DEMO ACCOUNTS
-- =====================================================================================
DO $$
BEGIN
    IF '${seedDemoData}' = 'true' THEN
        INSERT INTO staff_members (id, facility_id, name, role, employment_status, is_active, created_at, updated_at, contact, version)
        VALUES
            (1, 100, 'manager1', 'FACILITY_MANAGER', 'ACTIVE', true, NOW(), NOW(), '1234567890', 0),
            (2, 100, 'staff1', 'DOCTOR', 'ACTIVE', true, NOW(), NOW(), '1234567890', 0)
        ON CONFLICT (id) DO NOTHING;

        PERFORM setval('staff_members_id_seq', (SELECT MAX(id) FROM staff_members));
    END IF;
END $$;
