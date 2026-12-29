INSERT INTO permissions (id, code, description)
VALUES (gen_random_uuid(), 'project:manage', 'Create, update and delete projects') ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT organization_role.id, project_permission.id
FROM roles organization_role
         JOIN permissions project_permission ON project_permission.code = 'project:manage'
WHERE organization_role.scope = 'ORGANIZATION'
  AND organization_role.name IN ('OWNER', 'ADMIN') ON CONFLICT DO NOTHING;
