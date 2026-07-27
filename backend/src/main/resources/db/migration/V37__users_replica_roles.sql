ALTER TABLE users ADD COLUMN IF NOT EXISTS roles TEXT;

-- Migrate existing roles for users from user_roles and roles tables
UPDATE users u
SET roles = (
    SELECT string_agg(r.name, ',')
    FROM user_roles ur
    JOIN roles r ON ur.role_id = r.id
    WHERE ur.user_id = u.id
);
