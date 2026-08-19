MERGE INTO user_accounts dst
USING (
    SELECT 1 AS id,
           'admin' AS username,
           '$2a$10$hW5fUTjzkgN/5.jFQ6QOSuRXq1SxM/gf7n7x1YgnSUZXoqBYwygJy' AS password_hash,
           'admin@enterprise.com' AS email
    FROM dual
) src
ON (dst.id = src.id)
WHEN NOT MATCHED THEN
    INSERT (id, username, password_hash, email, created_at, updated_at)
    VALUES (src.id, src.username, src.password_hash, src.email, SYSTIMESTAMP, SYSTIMESTAMP);

MERGE INTO user_roles dst
USING (SELECT 1 AS user_id, 'ROLE_ADMIN' AS role FROM dual) src
ON (dst.user_id = src.user_id AND dst.role = src.role)
WHEN NOT MATCHED THEN
    INSERT (user_id, role)
    VALUES (src.user_id, src.role);

MERGE INTO user_roles dst
USING (SELECT 1 AS user_id, 'ROLE_USER' AS role FROM dual) src
ON (dst.user_id = src.user_id AND dst.role = src.role)
WHEN NOT MATCHED THEN
    INSERT (user_id, role)
    VALUES (src.user_id, src.role);
