-- =====================================================================================
-- DEV/DEMO-ONLY SEED DATA - MUST NOT RUN AGAINST PRODUCTION DATABASES
-- =====================================================================================
-- This migration creates demo accounts (manager1 / staff1) with a shared, publicly
-- known password hash purely for local development and demo purposes. It is gated by
-- the Flyway placeholder ${seedDemoData}, which is bound to the SEED_DEMO_DATA
-- environment variable (see application.yml -> spring.flyway.placeholders). Set
-- SEED_DEMO_DATA=false (the recommended setting for any production-like environment)
-- to make this migration a no-op while still preserving Flyway's version history.
--
-- Demo login: username manager1 or staff1, password Password123!
-- =====================================================================================
DO $$
BEGIN
    IF '${seedDemoData}' = 'true' THEN
        INSERT INTO users (id, username, password_hash, created_at, updated_at)
        VALUES
            (1, 'manager1', '$2b$10$7ny83a31viMEB4N.I8VUreTVEUoe7UT0RdLbO2..YH1yu3OHd2Kk.', NOW(), NOW()),
            (2, 'staff1', '$2b$10$7ny83a31viMEB4N.I8VUreTVEUoe7UT0RdLbO2..YH1yu3OHd2Kk.', NOW(), NOW())
        ON CONFLICT (id) DO NOTHING;

        INSERT INTO role_mappings (user_id, role, created_at)
        VALUES
            (1, 'FACILITY_MANAGER', NOW()),
            (2, 'GROUND_STAFF', NOW())
        ON CONFLICT DO NOTHING;

        INSERT INTO facility_user_scopes (user_id, facility_id, facility_name, created_at)
        VALUES
            (1, 100, 'St. Jude General Hospital', NOW()),
            (2, 100, 'St. Jude General Hospital', NOW())
        ON CONFLICT DO NOTHING;

        PERFORM setval('users_id_seq', (SELECT MAX(id) FROM users));
    END IF;
END $$;
