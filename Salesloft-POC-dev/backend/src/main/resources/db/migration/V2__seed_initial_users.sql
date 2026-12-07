-- =====================================================================================
-- DEV/DEMO-ONLY SEED DATA - MUST NOT RUN AGAINST PRODUCTION DATABASES
-- =====================================================================================
-- This migration creates demo accounts (manager1 / staff1) only when explicitly
-- enabled. The password hash is supplied through DEMO_PASSWORD_HASH and is never
-- stored in source control. Keep SEED_DEMO_DATA=false outside disposable demo
-- environments.
-- =====================================================================================
DO $$
BEGIN
    IF '${seedDemoData}' = 'true' THEN
        IF length('${demoPasswordHash}') < 20 THEN
            RAISE EXCEPTION 'DEMO_PASSWORD_HASH must be supplied when SEED_DEMO_DATA=true';
        END IF;

        INSERT INTO users (id, username, password_hash, created_at, updated_at)
        VALUES
            (1, 'manager1', '${demoPasswordHash}', NOW(), NOW()),
            (2, 'staff1', '${demoPasswordHash}', NOW(), NOW())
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
