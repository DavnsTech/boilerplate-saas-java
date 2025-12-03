-- Tenants
CREATE TABLE tenants (
    id BIGSERIAL PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255) UNIQUE,
    stripe_customer_id VARCHAR(255),
    stripe_subscription_id VARCHAR(255),
    plan_code VARCHAR(50),
    default_locale VARCHAR(10) DEFAULT 'en',
    is_active BOOLEAN DEFAULT true,
    sso_enabled BOOLEAN DEFAULT false,
    sso_issuer VARCHAR(500),
    sso_client_id VARCHAR(255),
    sso_client_secret_encrypted TEXT,
    settings TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_tenants_slug ON tenants(slug);
CREATE INDEX idx_tenants_domain ON tenants(domain);

-- Permissions
CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    module VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Roles
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_system BOOLEAN DEFAULT false,
    tenant_id BIGINT REFERENCES tenants(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_roles_tenant ON roles(tenant_id);

-- Role permissions
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL REFERENCES roles(id),
    permission_id BIGINT NOT NULL REFERENCES permissions(id),
    PRIMARY KEY (role_id, permission_id)
);

-- Users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    tenant_id BIGINT REFERENCES tenants(id),
    external_id VARCHAR(255),
    auth_provider VARCHAR(50) DEFAULT 'LOCAL',
    is_active BOOLEAN DEFAULT true,
    email_verified BOOLEAN DEFAULT false,
    email_verified_at TIMESTAMP,
    last_login_at TIMESTAMP,
    failed_login_attempts INT DEFAULT 0,
    locked_until TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_tenant ON users(tenant_id);

-- User roles
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id),
    role_id BIGINT NOT NULL REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

-- Global config
CREATE TABLE global_config (
    id BIGSERIAL PRIMARY KEY,
    config_key VARCHAR(255) NOT NULL UNIQUE,
    config_value TEXT,
    value_type VARCHAR(50) DEFAULT 'STRING',
    description TEXT,
    is_secret BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Seed system roles
INSERT INTO roles (code, name, description, is_system) VALUES
('SUPER_ADMIN', 'Super Administrator', 'Full system access', true),
('STAFF_GLOBAL', 'Global Staff', 'Global support staff', true),
('TENANT_ADMIN', 'Tenant Administrator', 'Tenant admin access', true),
('TENANT_STAFF', 'Tenant Staff', 'Tenant staff access', true),
('TENANT_USER', 'Tenant User', 'Regular tenant user', true);

-- Seed permissions
INSERT INTO permissions (code, name, module) VALUES
('TENANT_CREATE', 'Create Tenant', 'TENANT'),
('TENANT_READ', 'Read Tenant', 'TENANT'),
('TENANT_UPDATE', 'Update Tenant', 'TENANT'),
('TENANT_DELETE', 'Delete Tenant', 'TENANT'),
('USER_CREATE', 'Create User', 'USER'),
('USER_READ', 'Read User', 'USER'),
('USER_UPDATE', 'Update User', 'USER'),
('USER_DELETE', 'Delete User', 'USER'),
('CONFIG_READ', 'Read Config', 'CONFIG'),
('CONFIG_UPDATE', 'Update Config', 'CONFIG');
