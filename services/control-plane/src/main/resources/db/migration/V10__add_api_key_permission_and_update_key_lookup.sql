INSERT INTO permissions (id, code, description)
VALUES (gen_random_uuid(), 'apikey:manage', 'Create, list and revoke API keys') ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT organization_role.id, api_key_permission.id
FROM roles organization_role
         JOIN permissions api_key_permission ON api_key_permission.code = 'apikey:manage'
WHERE organization_role.scope = 'ORGANIZATION'
  AND organization_role.name IN ('OWNER', 'ADMIN') ON CONFLICT DO NOTHING;

CREATE
OR REPLACE FUNCTION auth_find_api_key(p_key_hash VARCHAR)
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
SELECT api_key.id,
       api_key.organization_id,
       api_key.project_id,
       api_key.scopes,
       api_key.expires_at,
       api_key.revoked_at
FROM api_keys api_key
         JOIN organizations organization
              ON organization.id = api_key.organization_id AND organization.deleted_at IS NULL
         LEFT JOIN projects project ON project.id = api_key.project_id
WHERE api_key.key_hash = p_key_hash
  AND (api_key.project_id IS NULL OR project.deleted_at IS NULL)
    $$;
