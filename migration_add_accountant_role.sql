-- Adds the default "Accountant" team role to every garage that already has roles.
-- New garages get it automatically from GarageRoleService.defaultRoles().
-- Run once. Garages that already have a role named "Accountant" are skipped.

INSERT INTO garage_team_role (garage_id, name, description, is_system, created_at, updated_at)
SELECT DISTINCT r.garage_id, 'Accountant', 'Handles invoices and financial reports', b'0', NOW(6), NOW(6)
FROM garage_team_role r
WHERE NOT EXISTS (
    SELECT 1 FROM garage_team_role a WHERE a.garage_id = r.garage_id AND a.name = 'Accountant'
);

INSERT INTO garage_team_role_permission (role_id, permission)
SELECT a.id, p.permission
FROM garage_team_role a
JOIN (SELECT 'INVOICE_VIEW' AS permission
      UNION ALL SELECT 'INVOICE_MANAGE'
      UNION ALL SELECT 'ANALYTICS_VIEW'
      UNION ALL SELECT 'INVENTORY_VIEW') p
WHERE a.name = 'Accountant'
  AND a.is_system = b'0'
  AND NOT EXISTS (SELECT 1 FROM garage_team_role_permission x WHERE x.role_id = a.id);
