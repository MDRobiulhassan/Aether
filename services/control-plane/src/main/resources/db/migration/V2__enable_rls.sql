-- V2: Row-Level Security
DO
$$
BEGIN
    IF
NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'aether_app') THEN
CREATE ROLE aether_app NOLOGIN;
END IF;
    IF
NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'aether_worker') THEN
CREATE ROLE aether_worker NOLOGIN;
END IF;
END $$;

GRANT USAGE ON SCHEMA
public TO aether_app, aether_worker;
GRANT
SELECT,
INSERT
,
UPDATE,
DELETE
ON ALL TABLES IN SCHEMA public TO aether_app;
ALTER
DEFAULT PRIVILEGES IN SCHEMA public
    GRANT
SELECT,
INSERT
,
UPDATE,
DELETE
ON TABLES TO aether_app;

GRANT SELECT, UPDATE ON jobs TO aether_worker;
GRANT SELECT, INSERT, UPDATE ON job_attempts TO aether_worker;
GRANT SELECT ON projects TO aether_worker;
GRANT INSERT ON audit_logs TO aether_worker;

-- ---- helpers ----
CREATE FUNCTION app_org_id() RETURNS uuid
    LANGUAGE sql STABLE
    AS $$
SELECT NULLIF(current_setting('app.current_org_id', true), '') ::uuid $$;

CREATE FUNCTION app_user_id() RETURNS uuid
    LANGUAGE sql STABLE
    AS $$
SELECT NULLIF(current_setting('app.current_user_id', true), '') ::uuid $$;

-- ---- organizations ----
ALTER TABLE organizations ENABLE ROW LEVEL SECURITY;

CREATE
POLICY org_select ON organizations FOR
SELECT
    USING (id = app_org_id()
    OR id IN (SELECT organization_id FROM organization_members
    WHERE user_id = app_user_id()));
CREATE
POLICY org_insert ON organizations FOR INSERT
    WITH CHECK (true);
CREATE
POLICY org_update ON organizations FOR
UPDATE
    USING (id = app_org_id())
WITH CHECK (id = app_org_id());

-- ---- organization_members ----
ALTER TABLE organization_members ENABLE ROW LEVEL SECURITY;

CREATE
POLICY om_tenant ON organization_members
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());
CREATE
POLICY om_self_read ON organization_members FOR
SELECT
    USING (user_id = app_user_id());

-- ---- tables with a direct organization_id ----
ALTER TABLE projects ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON projects
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());

ALTER TABLE jobs ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON jobs
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());

ALTER TABLE api_keys ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON api_keys
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());

ALTER TABLE audit_logs ENABLE ROW LEVEL SECURITY;
CREATE
POLICY audit_select ON audit_logs FOR
SELECT
    USING (organization_id = app_org_id());
CREATE
POLICY audit_insert ON audit_logs FOR INSERT
    WITH CHECK (organization_id IS NULL OR organization_id = app_org_id());

-- ---- child tables: inherit isolation from the parent  ----
ALTER TABLE project_members ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON project_members
    USING (EXISTS (SELECT 1 FROM projects p WHERE p.id = project_id))
    WITH CHECK (EXISTS (SELECT 1 FROM projects p WHERE p.id = project_id));

ALTER TABLE job_attempts ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON job_attempts
    USING (EXISTS (SELECT 1 FROM jobs j WHERE j.id = job_id))
    WITH CHECK (EXISTS (SELECT 1 FROM jobs j WHERE j.id = job_id));

-- ---- worker: cross-tenant access ----
CREATE
POLICY worker_all ON jobs         TO aether_worker USING (true) WITH CHECK (true);
CREATE
POLICY worker_all ON job_attempts TO aether_worker USING (true) WITH CHECK (true);
CREATE
POLICY worker_read ON projects FOR SELECT TO aether_worker USING (true);
CREATE
POLICY worker_insert ON audit_logs FOR INSERT TO aether_worker WITH CHECK (true);

CREATE FUNCTION auth_find_api_key(p_key_hash VARCHAR)
    RETURNS TABLE
            (
                id              UUID,
                organization_id UUID,
                project_id      UUID,
                scopes          TEXT[],
                expires_at      TIMESTAMPTZ,
                revoked_at      TIMESTAMPTZ
            )
    LANGUAGE sql STABLE SECURITY DEFINER
    SET search_path = public, pg_temp
    AS $$
SELECT k.id, k.organization_id, k.project_id, k.scopes, k.expires_at, k.revoked_at
FROM api_keys k
WHERE k.key_hash = p_key_hash
    $$;
REVOKE ALL ON FUNCTION auth_find_api_key(VARCHAR) FROM PUBLIC;
GRANT
EXECUTE
ON
FUNCTION
auth_find_api_key
(VARCHAR) TO aether_app;
