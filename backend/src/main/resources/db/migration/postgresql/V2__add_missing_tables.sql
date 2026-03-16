-- Application logs
CREATE TABLE application_logs (
    id BIGSERIAL PRIMARY KEY,
    level VARCHAR(10) NOT NULL,
    logger_name VARCHAR(255),
    message TEXT,
    stack_trace TEXT,
    thread_name VARCHAR(100),
    tenant_id BIGINT,
    user_id BIGINT,
    request_id VARCHAR(50),
    logged_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_applog_level ON application_logs(level);
CREATE INDEX idx_applog_created ON application_logs(created_at);
CREATE INDEX idx_applog_logger ON application_logs(logger_name);

-- Audit logs
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT,
    user_id BIGINT,
    user_email VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    details TEXT,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_audit_tenant ON audit_logs(tenant_id);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_created ON audit_logs(created_at);

-- Backups
CREATE TABLE backups (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT,
    filename VARCHAR(255) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    file_size BIGINT,
    type VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL DEFAULT 'PENDING',
    completed_at TIMESTAMP,
    error_message TEXT,
    description VARCHAR(255),
    version_number INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Plans
CREATE TABLE plans (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    display_name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    monthly_price NUMERIC(10, 2) NOT NULL,
    yearly_price NUMERIC(10, 2),
    stripe_price_id_monthly VARCHAR(255),
    stripe_price_id_yearly VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Plan features (ElementCollection for Plan)
CREATE TABLE plan_features (
    plan_id BIGINT NOT NULL REFERENCES plans(id),
    feature_key VARCHAR(255) NOT NULL,
    feature_value VARCHAR(255),
    PRIMARY KEY (plan_id, feature_key)
);

-- Subscriptions
CREATE TABLE subscriptions (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    plan_id BIGINT NOT NULL REFERENCES plans(id),
    stripe_subscription_id VARCHAR(255),
    stripe_customer_id VARCHAR(255),
    status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE',
    billing_interval VARCHAR(255) NOT NULL DEFAULT 'MONTHLY',
    current_period_start TIMESTAMP,
    current_period_end TIMESTAMP,
    canceled_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Invoices
CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    subscription_id BIGINT REFERENCES subscriptions(id),
    stripe_invoice_id VARCHAR(255),
    amount NUMERIC(10, 2) NOT NULL,
    tax NUMERIC(10, 2),
    amount_paid NUMERIC(10, 2),
    status VARCHAR(255) NOT NULL DEFAULT 'DRAFT',
    invoice_number VARCHAR(255),
    invoice_pdf_url VARCHAR(255),
    hosted_invoice_url VARCHAR(255),
    due_date TIMESTAMP,
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Chat rooms
CREATE TABLE chat_rooms (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL DEFAULT 'SUPPORT',
    is_closed BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Chat room participants (ElementCollection for ChatRoom)
CREATE TABLE chat_room_participants (
    room_id BIGINT NOT NULL REFERENCES chat_rooms(id),
    user_id BIGINT NOT NULL,
    PRIMARY KEY (room_id, user_id)
);

-- Chat messages
CREATE TABLE chat_messages (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    room_id BIGINT NOT NULL REFERENCES chat_rooms(id),
    sender_id BIGINT NOT NULL,
    sender_name VARCHAR(255),
    content TEXT NOT NULL,
    type VARCHAR(255) NOT NULL DEFAULT 'TEXT',
    read_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE INDEX idx_chatmsg_room ON chat_messages(room_id);
CREATE INDEX idx_chatmsg_created ON chat_messages(created_at);

-- Tickets
CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    subject VARCHAR(255) NOT NULL,
    description TEXT,
    reporter_id BIGINT NOT NULL,
    assignee_id BIGINT,
    status VARCHAR(255) NOT NULL DEFAULT 'OPEN',
    priority VARCHAR(255) NOT NULL DEFAULT 'MEDIUM',
    chat_room_id BIGINT REFERENCES chat_rooms(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- CMS pages
CREATE TABLE cms_pages (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    content TEXT,
    meta_title VARCHAR(255),
    meta_description VARCHAR(500),
    is_published BOOLEAN DEFAULT false,
    published_at TIMESTAMP,
    author_id BIGINT,
    type VARCHAR(255) NOT NULL DEFAULT 'CONTENT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (tenant_id, slug)
);

-- CMS page title i18n (ElementCollection for Page)
CREATE TABLE cms_page_i18n (
    page_id BIGINT NOT NULL REFERENCES cms_pages(id),
    locale VARCHAR(255) NOT NULL,
    title_i18n VARCHAR(255),
    PRIMARY KEY (page_id, locale)
);

-- CMS page content i18n (ElementCollection for Page)
CREATE TABLE cms_page_content_i18n (
    page_id BIGINT NOT NULL REFERENCES cms_pages(id),
    locale VARCHAR(255) NOT NULL,
    content_i18n TEXT,
    PRIMARY KEY (page_id, locale)
);

-- Themes
CREATE TABLE themes (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    is_default BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Theme colors (ElementCollection for Theme)
CREATE TABLE theme_colors (
    theme_id BIGINT NOT NULL REFERENCES themes(id),
    color_key VARCHAR(255) NOT NULL,
    color_value VARCHAR(255),
    PRIMARY KEY (theme_id, color_key)
);

-- Theme fonts (ElementCollection for Theme)
CREATE TABLE theme_fonts (
    theme_id BIGINT NOT NULL REFERENCES themes(id),
    font_key VARCHAR(255) NOT NULL,
    font_value VARCHAR(255),
    PRIMARY KEY (theme_id, font_key)
);

-- Theme variables (ElementCollection for Theme)
CREATE TABLE theme_variables (
    theme_id BIGINT NOT NULL REFERENCES themes(id),
    variable_key VARCHAR(255) NOT NULL,
    variable_value VARCHAR(255),
    PRIMARY KEY (theme_id, variable_key)
);

-- Translations
CREATE TABLE translations (
    id BIGSERIAL PRIMARY KEY,
    locale VARCHAR(10) NOT NULL,
    translation_key VARCHAR(255) NOT NULL,
    translation_value TEXT,
    tenant_id BIGINT,
    namespace VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (locale, translation_key, tenant_id)
);

-- Modules
CREATE TABLE modules (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT true,
    requires_plan VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 0,
    icon VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Tenant modules
CREATE TABLE tenant_modules (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    module_id BIGINT NOT NULL REFERENCES modules(id),
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (tenant_id, module_id)
);

-- Tenant module settings (ElementCollection for TenantModule)
CREATE TABLE tenant_module_settings (
    tenant_module_id BIGINT NOT NULL REFERENCES tenant_modules(id),
    setting_key VARCHAR(255) NOT NULL,
    setting_value VARCHAR(255),
    PRIMARY KEY (tenant_module_id, setting_key)
);

-- Legal documents
CREATE TABLE legal_documents (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    type VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    version_number INT NOT NULL DEFAULT 1,
    effective_date TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (tenant_id, type)
);

-- Legal document i18n (ElementCollection for LegalDocument)
CREATE TABLE legal_document_i18n (
    document_id BIGINT NOT NULL REFERENCES legal_documents(id),
    locale VARCHAR(255) NOT NULL,
    content_i18n TEXT,
    PRIMARY KEY (document_id, locale)
);

-- SSO configurations
CREATE TABLE sso_configurations (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    provider VARCHAR(255) NOT NULL,
    client_id VARCHAR(255) NOT NULL,
    client_secret_encrypted TEXT NOT NULL,
    authorization_uri VARCHAR(255),
    token_uri VARCHAR(255),
    user_info_uri VARCHAR(255),
    jwk_set_uri VARCHAR(255),
    scopes VARCHAR(255),
    is_enabled BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (tenant_id, provider)
);

-- Wiki pages
CREATE TABLE wiki_pages (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    content TEXT,
    parent_id BIGINT,
    author_id BIGINT NOT NULL,
    is_published BOOLEAN DEFAULT false,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (tenant_id, slug)
);

-- Notes
CREATE TABLE notes (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id),
    title VARCHAR(255) NOT NULL,
    content TEXT,
    owner_id BIGINT NOT NULL,
    is_pinned BOOLEAN DEFAULT false,
    color VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);
