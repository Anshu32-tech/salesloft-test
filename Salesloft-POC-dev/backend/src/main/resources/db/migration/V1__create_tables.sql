-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMP DEFAULT NOW() NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

-- Create role_mappings table
CREATE TABLE IF NOT EXISTS role_mappings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW() NOT NULL,
    CONSTRAINT chk_role CHECK (role IN ('FACILITY_MANAGER', 'GROUND_STAFF'))
);

CREATE INDEX IF NOT EXISTS idx_role_mappings_user_id ON role_mappings(user_id);

-- Create facility_user_scopes table
CREATE TABLE IF NOT EXISTS facility_user_scopes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    facility_id BIGINT NOT NULL,
    facility_name VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW() NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_facility_user_scopes_user_id ON facility_user_scopes(user_id);
CREATE INDEX IF NOT EXISTS idx_facility_user_scopes_facility ON facility_user_scopes(facility_id, user_id);
