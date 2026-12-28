INSERT INTO permissions (id, code, description)
VALUES (gen_random_uuid(), 'audit:read', 'View the organization audit log') ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT organization_role.id, audit_permission.id
FROM roles organization_role
         JOIN permissions audit_permission ON audit_permission.code = 'audit:read'
WHERE organization_role.scope = 'ORGANIZATION'
  AND organization_role.name IN ('OWNER', 'ADMIN') ON CONFLICT DO NOTHING;

REVOKE UPDATE, DELETE ON audit_logs FROM aether_app;
