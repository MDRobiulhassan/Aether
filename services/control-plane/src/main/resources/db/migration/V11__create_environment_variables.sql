ALTER TABLE project_environments
    ADD CONSTRAINT uk_project_environments_id_organization UNIQUE (id, organization_id);

CREATE TABLE environment_variables
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    organization_id UUID         NOT NULL,
    environment_id  UUID         NOT NULL,
    name            VARCHAR(100) NOT NULL,
    encrypted_value TEXT         NOT NULL,
    is_secret       BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_environment_variables_environment FOREIGN KEY (environment_id, organization_id)
        REFERENCES project_environments (id, organization_id) ON DELETE CASCADE,
    CONSTRAINT uk_environment_variables_name UNIQUE (environment_id, name),
    CONSTRAINT ck_environment_variables_name CHECK (name ~ '^[A-Z_][A-Z0-9_]*$'
)
    );

ALTER TABLE environment_variables ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON environment_variables
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());

GRANT SELECT, INSERT, UPDATE, DELETE ON environment_variables TO aether_app;
