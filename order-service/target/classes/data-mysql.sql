INSERT INTO user_accounts (id, username, password_hash, email, created_at, updated_at)
VALUES (1, 'admin', '$2a$10$hW5fUTjzkgN/5.jFQ6QOSuRXq1SxM/gf7n7x1YgnSUZXoqBYwygJy', 'admin@enterprise.com', NOW(), NOW())
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO user_roles (user_id, role)
VALUES (1, 'ROLE_ADMIN')
ON DUPLICATE KEY UPDATE role = role;

INSERT INTO user_roles (user_id, role)
VALUES (1, 'ROLE_USER')
ON DUPLICATE KEY UPDATE role = role;
