-- App config KV table for system-wide configuration
CREATE TABLE app_config (
    key         VARCHAR(100) PRIMARY KEY,
    value       TEXT         NOT NULL,
    description VARCHAR(255),
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER update_app_config_updated_at
    BEFORE UPDATE ON app_config
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Default configuration entries
INSERT INTO app_config (key, value, description)
VALUES ('allow_phone_register', 'false', 'Allow registration via phone number and OTP'),
       ('allow_username_register', 'true', 'Allow registration via username, email and password'),
       ('allow_account_recovery', 'false', 'Allow account recovery via phone OTP');
