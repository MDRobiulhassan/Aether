-- ============================ identity ===============================

CREATE TABLE users
(
    id                UUID PRIMARY KEY,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by        UUID,
    updated_by        UUID,
    deleted_at        TIMESTAMPTZ,
    deleted_by        UUID,
    name              VARCHAR(120) NOT NULL,
    email             VARCHAR(254) NOT NULL,
    password_hash     VARCHAR(255),
    avatar_url        VARCHAR(2048),
    status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    email_verified_at TIMESTAMPTZ,
    CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE', 'SUSPENDED')),
    CONSTRAINT ck_users_email_lowercase CHECK (email = lower(email))
);
CREATE UNIQUE INDEX uq_users_email ON users (email) WHERE deleted_at IS NULL;

CREATE TABLE user_identities
(
    id               UUID PRIMARY KEY,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    user_id          UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    provider         VARCHAR(30)  NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,
    provider_email   VARCHAR(255),
    last_login_at    TIMESTAMPTZ,
    CONSTRAINT uk_user_identity_provider_subject UNIQUE (provider, provider_subject),
    CONSTRAINT ck_user_identities_provider CHECK (provider IN ('GOOGLE', 'GITHUB'))
);
CREATE INDEX ix_user_identities_user ON user_identities (user_id);

CREATE TABLE refresh_tokens
(
    id             UUID PRIMARY KEY,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    user_id        UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    family_id      UUID        NOT NULL,
    token_hash     VARCHAR(64) NOT NULL,
    expires_at     TIMESTAMPTZ NOT NULL,
    revoked_at     TIMESTAMPTZ,
    replaced_by_id UUID        REFERENCES refresh_tokens (id) ON DELETE SET NULL,
    last_used_at   TIMESTAMPTZ,
    CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash)
);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);
CREATE INDEX ix_refresh_tokens_family ON refresh_tokens (family_id);
CREATE INDEX ix_refresh_tokens_expires ON refresh_tokens (expires_at);
CREATE INDEX ix_refresh_tokens_replaced_by ON refresh_tokens (replaced_by_id) WHERE replaced_by_id IS NOT NULL;

CREATE TABLE email_verification_tokens
(
    id         UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    user_id    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at    TIMESTAMPTZ,
    CONSTRAINT uk_email_verification_tokens_token_hash UNIQUE (token_hash)
);
CREATE INDEX ix_email_verification_tokens_user ON email_verification_tokens (user_id);
CREATE INDEX ix_email_verification_tokens_expires ON email_verification_tokens (expires_at);

CREATE TABLE password_reset_tokens
(
    id         UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    user_id    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at    TIMESTAMPTZ,
    CONSTRAINT uk_password_reset_tokens_token_hash UNIQUE (token_hash)
);
CREATE INDEX ix_password_reset_tokens_user ON password_reset_tokens (user_id);
CREATE INDEX ix_password_reset_tokens_expires ON password_reset_tokens (expires_at);

-- =========================== organization ============================

CREATE TABLE organizations
(
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by  UUID,
    updated_by  UUID,
    deleted_at  TIMESTAMPTZ,
    deleted_by  UUID,
    name        VARCHAR(120) NOT NULL,
    slug        VARCHAR(100) NOT NULL,
    description TEXT,
    CONSTRAINT ck_organizations_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'
)
    );
CREATE UNIQUE INDEX uq_organizations_slug ON organizations (slug) WHERE deleted_at IS NULL;

CREATE TABLE roles
(
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by  UUID,
    updated_by  UUID,
    name        VARCHAR(50) NOT NULL,
    scope       VARCHAR(30) NOT NULL,
    description TEXT,
    is_system   BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_role_scope_name UNIQUE (scope, name),
    CONSTRAINT ck_roles_scope CHECK (scope IN ('ORGANIZATION', 'PROJECT'))
);

CREATE TABLE permissions
(
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by  UUID,
    updated_by  UUID,
    code        VARCHAR(100) NOT NULL,
    description TEXT,
    CONSTRAINT uk_permissions_code UNIQUE (code)
);

CREATE TABLE role_permissions
(
    role_id       UUID NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions (id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);
CREATE INDEX ix_role_permissions_permission ON role_permissions (permission_id);

CREATE TABLE organization_members
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    organization_id UUID        NOT NULL REFERENCES organizations (id),
    user_id         UUID        NOT NULL REFERENCES users (id),
    role_id         UUID        NOT NULL REFERENCES roles (id),
    CONSTRAINT uk_organization_member UNIQUE (organization_id, user_id)
);
CREATE INDEX ix_organization_members_user ON organization_members (user_id);

-- ============================== project ==============================

CREATE TABLE projects
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    deleted_at      TIMESTAMPTZ,
    deleted_by      UUID,
    organization_id UUID         NOT NULL REFERENCES organizations (id),
    name            VARCHAR(120) NOT NULL,
    slug            VARCHAR(100) NOT NULL,
    description     TEXT,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_projects_id_organization UNIQUE (id, organization_id),
    CONSTRAINT ck_projects_status CHECK (status IN ('ACTIVE', 'ARCHIVED', 'SUSPENDED')),
    CONSTRAINT ck_projects_slug CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'
)
    );
CREATE UNIQUE INDEX uq_projects_org_slug ON projects (organization_id, slug) WHERE deleted_at IS NULL;

CREATE TABLE project_members
(
    id         UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    project_id UUID        NOT NULL REFERENCES projects (id),
    user_id    UUID        NOT NULL REFERENCES users (id),
    role_id    UUID        NOT NULL REFERENCES roles (id),
    CONSTRAINT uk_project_member UNIQUE (project_id, user_id)
);
CREATE INDEX ix_project_members_user ON project_members (user_id);

CREATE TABLE api_keys
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    organization_id UUID         NOT NULL REFERENCES organizations (id),
    project_id      UUID,
    name            VARCHAR(100) NOT NULL,
    key_prefix      VARCHAR(30)  NOT NULL,
    key_hash        VARCHAR(64)  NOT NULL,
    scopes          TEXT[]       NOT NULL,
    expires_at      TIMESTAMPTZ,
    last_used_at    TIMESTAMPTZ,
    revoked_at      TIMESTAMPTZ,
    CONSTRAINT uk_api_keys_key_hash UNIQUE (key_hash),
    CONSTRAINT fk_api_keys_project_org FOREIGN KEY (project_id, organization_id)
        REFERENCES projects (id, organization_id)
);
CREATE INDEX ix_api_keys_org ON api_keys (organization_id);
CREATE INDEX ix_api_keys_project ON api_keys (project_id) WHERE project_id IS NOT NULL;

-- ================================ job ================================

CREATE TABLE jobs
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    version         BIGINT      NOT NULL DEFAULT 0,
    organization_id UUID        NOT NULL,
    project_id      UUID        NOT NULL,
    name            VARCHAR(150),
    job_type        VARCHAR(50) NOT NULL,
    payload         JSONB       NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    priority        SMALLINT    NOT NULL DEFAULT 0,
    max_attempts    SMALLINT    NOT NULL DEFAULT 3,
    attempt_count   SMALLINT    NOT NULL DEFAULT 0,
    timeout_seconds INTEGER     NOT NULL DEFAULT 300,
    next_run_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    locked_by       VARCHAR(100),
    locked_until    TIMESTAMPTZ,
    idempotency_key VARCHAR(128),
    started_at      TIMESTAMPTZ,
    completed_at    TIMESTAMPTZ,
    CONSTRAINT fk_jobs_project_org FOREIGN KEY (project_id, organization_id)
        REFERENCES projects (id, organization_id),
    CONSTRAINT ck_jobs_status CHECK (status IN ('PENDING', 'QUEUED', 'RUNNING', 'SUCCEEDED', 'FAILED', 'CANCELLED')),
    CONSTRAINT ck_jobs_max_attempts CHECK (max_attempts > 0),
    CONSTRAINT ck_jobs_attempt_count CHECK (attempt_count >= 0),
    CONSTRAINT ck_jobs_timeout_seconds CHECK (timeout_seconds > 0)
);
CREATE UNIQUE INDEX uq_jobs_project_idempotency ON jobs (project_id, idempotency_key) WHERE idempotency_key IS NOT NULL;
CREATE INDEX ix_jobs_project_created ON jobs (project_id, created_at DESC);
CREATE INDEX ix_jobs_org_created ON jobs (organization_id, created_at DESC);
CREATE INDEX ix_jobs_poll ON jobs (priority DESC, next_run_at) WHERE status IN ('PENDING', 'QUEUED');
CREATE INDEX ix_jobs_lease ON jobs (locked_until) WHERE status = 'RUNNING';

CREATE TABLE job_attempts
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    job_id          UUID        NOT NULL REFERENCES jobs (id) ON DELETE CASCADE,
    attempt_number  SMALLINT    NOT NULL,
    status          VARCHAR(30) NOT NULL,
    worker_id       VARCHAR(100),
    started_at      TIMESTAMPTZ,
    finished_at     TIMESTAMPTZ,
    exit_code       INTEGER,
    error_message   TEXT,
    result          JSONB,
    log_storage_key TEXT,
    log_size_bytes  BIGINT,
    CONSTRAINT uk_job_attempt_number UNIQUE (job_id, attempt_number),
    CONSTRAINT ck_job_attempts_status CHECK (status IN ('RUNNING', 'SUCCEEDED', 'FAILED', 'TIMED_OUT', 'CANCELLED'))
);

-- ============================== audit ================================

CREATE TABLE audit_logs
(
    id               UUID PRIMARY KEY,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    organization_id  UUID,
    actor_user_id    UUID,
    actor_api_key_id UUID,
    actor_type       VARCHAR(30)  NOT NULL,
    action           VARCHAR(100) NOT NULL,
    resource_type    VARCHAR(50),
    resource_id      UUID,
    metadata         JSONB,
    ip_address       INET,
    user_agent       TEXT,
    CONSTRAINT ck_audit_logs_actor_type CHECK (actor_type IN ('USER', 'SYSTEM', 'API_KEY'))
);
CREATE INDEX ix_audit_org_time ON audit_logs (organization_id, created_at DESC);
CREATE INDEX ix_audit_resource ON audit_logs (resource_type, resource_id);
CREATE INDEX ix_audit_actor_user ON audit_logs (actor_user_id, created_at DESC) WHERE actor_user_id IS NOT NULL;
CREATE INDEX ix_audit_created_brin ON audit_logs USING brin (created_at); -- retention scans

CREATE FUNCTION audit_logs_block_update() RETURNS trigger AS $$
BEGIN
    RAISE
EXCEPTION 'audit_logs rows are immutable';
END;
$$
LANGUAGE plpgsql;

CREATE TRIGGER trg_audit_logs_no_update
    BEFORE UPDATE
    ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION audit_logs_block_update();
