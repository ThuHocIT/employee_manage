-- Ensure admin account is not included in user list (employee_role = 1).
-- This migration is idempotent and safe to run multiple times.
UPDATE employees
SET employee_role = 0
WHERE employee_login_id = 'admin'
  AND (employee_role IS NULL OR employee_role <> 0);

