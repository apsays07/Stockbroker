CREATE TABLE mobile_verifications (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    phone_number VARCHAR(20) NOT NULL,
    otp_hash VARCHAR(255) NOT NULL,
    purpose VARCHAR(50) NOT NULL,
    attempts INT DEFAULT 0,
    expires_at TIMESTAMP NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

ALTER TABLE users 
ADD COLUMN mobile_verified BOOLEAN DEFAULT FALSE,
ADD COLUMN mobile_verified_at TIMESTAMP,
ADD COLUMN preferred_verification_method VARCHAR(20) DEFAULT 'EMAIL';

ALTER TABLE notification_preferences
ADD COLUMN sms_enabled BOOLEAN DEFAULT TRUE,
ADD COLUMN push_enabled BOOLEAN DEFAULT TRUE;

CREATE INDEX idx_mobile_verifications_user_id ON mobile_verifications(user_id);
CREATE INDEX idx_mobile_verifications_phone_number ON mobile_verifications(phone_number);
CREATE INDEX idx_mobile_verifications_expires_at ON mobile_verifications(expires_at);
