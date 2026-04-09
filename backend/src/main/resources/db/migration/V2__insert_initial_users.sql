-- Insert sample users (password is 'password123' hashed with BCrypt)

-- Admin user
INSERT INTO users (username, email, password, first_name, last_name, enabled, role, created_at, updated_at)
VALUES ('admin', 'admin@example.com', '$2a$10$xv5Z4FE4hPcf589zCIfxIeWMGcCN/zhOPTbpPeFCgx2arzZK36A1K', 'Admin', 'User', true, 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;

-- Manager user
INSERT INTO users (username, email, password, first_name, last_name, enabled, role, created_at, updated_at)
VALUES ('manager', 'manager@example.com', '$2a$10$xv5Z4FE4hPcf589zCIfxIeWMGcCN/zhOPTbpPeFCgx2arzZK36A1K', 'Manager', 'User', true, 'MANAGER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;

-- Regular user
INSERT INTO users (username, email, password, first_name, last_name, enabled, role, created_at, updated_at)
VALUES ('user', 'user@example.com', '$2a$10$xv5Z4FE4hPcf589zCIfxIeWMGcCN/zhOPTbpPeFCgx2arzZK36A1K', 'Regular', 'User', true, 'USER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;
