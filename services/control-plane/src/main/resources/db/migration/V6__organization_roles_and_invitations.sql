INSERT INTO permissions (id, code, description)
VALUES (gen_random_uuid(), 'organization:update', 'Edit organization details'),
       (gen_random_uuid(), 'organization:delete', 'Delete the organization'),
       (gen_random_uuid(), 'member:manage', 'Invite, remove and change members') ON CONFLICT (code) DO NOTHING;

INSERT INTO roles (id, name, scope, is_system)
VALUES (gen_random_uuid(), 'OWNER', 'ORGANIZATION', TRUE),
       (gen_random_uuid(), 'ADMIN', 'ORGANIZATION', TRUE),
       (gen_random_uuid(), 'MEMBER', 'ORGANIZATION', TRUE) ON CONFLICT (scope, name) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         JOIN permissions p
              ON (r.name = 'OWNER' AND p.code IN ('organization:update', 'organization:delete', 'member:manage'))
                  OR (r.name = 'ADMIN' AND p.code IN ('organization:update', 'member:manage'))
WHERE r.scope = 'ORGANIZATION' ON CONFLICT DO NOTHING;

-- ---- invitations ----
CREATE TABLE organization_invitations
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      UUID,
    updated_by      UUID,
    organization_id UUID         NOT NULL REFERENCES organizations (id),
    email           VARCHAR(254) NOT NULL,
    role_id         UUID         NOT NULL REFERENCES roles (id),
    token_hash      VARCHAR(64)  NOT NULL,
    expires_at      TIMESTAMPTZ  NOT NULL,
    accepted_at     TIMESTAMPTZ,
    CONSTRAINT uk_invitations_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_invitations_email_lowercase CHECK (email = lower(email))
);
CREATE UNIQUE INDEX uq_invitations_pending
    ON organization_invitations (organization_id, email) WHERE accepted_at IS NULL;

ALTER TABLE organization_invitations ENABLE ROW LEVEL SECURITY;
CREATE
POLICY tenant_isolation ON organization_invitations
    USING (organization_id = app_org_id())
    WITH CHECK (organization_id = app_org_id());

GRANT SELECT, INSERT, UPDATE, DELETE ON organization_invitations TO aether_app;

-- The invitee is not a member yet, so RLS would hide the invitation.
CREATE FUNCTION auth_find_invitation_org(p_token_hash VARCHAR)
    RETURNS UUID
    LANGUAGE sql STABLE SECURITY DEFINER
    SET search_path = public, pg_temp
AS $$
SELECT i.organization_id
FROM organization_invitations i
         JOIN organizations o ON o.id = i.organization_id AND o.deleted_at IS NULL
WHERE i.token_hash = p_token_hash
    $$;
REVOKE ALL ON FUNCTION auth_find_invitation_org(VARCHAR) FROM PUBLIC;
GRANT
EXECUTE
ON
FUNCTION
auth_find_invitation_org
(VARCHAR) TO aether_app;
