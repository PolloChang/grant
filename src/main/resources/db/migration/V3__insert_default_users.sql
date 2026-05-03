-- Insert default users
-- The password is 'password' encoded with BCrypt
-- UUIDs are generated for uid

INSERT INTO users (version, uid, status, username, password, role)
VALUES (
    0, 
    uuid_generate_v4(), 
    0, 
    'admin', 
    '$2a$10$XQYxN1yAItg/vM7lR0Dq2e6nI8eN8x6n1u0t/E5uQ0uD1/C6q1QmW', 
    'ROLE_ORG_ADMIN'
) ON CONFLICT (username) DO NOTHING;

INSERT INTO users (version, uid, status, username, password, role)
VALUES (
    0, 
    uuid_generate_v4(), 
    0, 
    'finance', 
    '$2a$10$XQYxN1yAItg/vM7lR0Dq2e6nI8eN8x6n1u0t/E5uQ0uD1/C6q1QmW', 
    'ROLE_FINANCE_ADMIN'
) ON CONFLICT (username) DO NOTHING;

INSERT INTO users (version, uid, status, username, password, role)
VALUES (
    0, 
    uuid_generate_v4(), 
    0, 
    'user', 
    '$2a$10$XQYxN1yAItg/vM7lR0Dq2e6nI8eN8x6n1u0t/E5uQ0uD1/C6q1QmW', 
    'ROLE_USER'
) ON CONFLICT (username) DO NOTHING;
