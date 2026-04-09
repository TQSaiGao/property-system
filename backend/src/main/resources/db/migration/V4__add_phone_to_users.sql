-- Add phone column to users for phone-based registration and OTP
ALTER TABLE users
    ADD COLUMN phone VARCHAR(20) UNIQUE;

CREATE INDEX idx_users_phone ON users (phone);

COMMENT ON COLUMN users.phone IS 'User phone number for SMS verification and phone-based login';
