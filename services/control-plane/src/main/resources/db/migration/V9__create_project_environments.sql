CREATE TABLE project_environments
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    organization_id UUID        NOT NULL,
    project_id      UUID        NOT NULL,
    name            VARCHAR(50) NOT NULL,
    CONSTRAINT fk_project_environments_project FOREIGN KEY (project_id, organization_id)
        REFERENCES projects (id, organization_id),
    CONSTRAINT uk_project_environments_name UNIQUE (project_id, name),
    CONSTRAINT ck_project_environments_name CHECK (name ~ '^[a-z0-9]+(-[a-z0-9]+)*$'
)
    );

ALTER TABLE project_environments ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON project_environments
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());

GRANT SELECT, INSERT, UPDATE, DELETE ON project_environments TO aether_app;
