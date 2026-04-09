-- OTP verification table for phone-based flows (registration, password reset)
CREATE TABLE otp_verifications (
    id         BIGSERIAL    PRIMARY KEY,
    phone      VARCHAR(20)  NOT NULL,
    otp_code   VARCHAR(6)   NOT NULL,
    purpose    VARCHAR(30)  NOT NULL,  -- 'REGISTER' | 'RESET_PASSWORD'
    expires_at TIMESTAMP    NOT NULL,
    verified   BOOLEAN      NOT NULL DEFAULT FALSE,
    used       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_otp_verifications_phone_purpose ON otp_verifications (phone, purpose, used);

COMMENT ON TABLE otp_verifications IS 'Stores OTP codes for phone verification flows';
COMMENT ON COLUMN otp_verifications.purpose IS 'REGISTER: phone registration; RESET_PASSWORD: account recovery';
COMMENT ON COLUMN otp_verifications.verified IS 'True after OTP is verified but before action is completed';
COMMENT ON COLUMN otp_verifications.used IS 'True after the OTP has been fully consumed';
