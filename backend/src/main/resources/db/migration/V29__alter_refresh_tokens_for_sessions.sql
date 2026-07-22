ALTER TABLE refresh_tokens RENAME COLUMN token TO token_hash;

ALTER TABLE refresh_tokens
ADD COLUMN device_name VARCHAR(255),
ADD COLUMN browser VARCHAR(255),
ADD COLUMN operating_system VARCHAR(255),
ADD COLUMN ip_address VARCHAR(255),
ADD COLUMN user_agent VARCHAR(512),
ADD COLUMN last_used_at TIMESTAMP WITH TIME ZONE,
ADD COLUMN revoked_at TIMESTAMP WITH TIME ZONE,
ADD COLUMN token_family VARCHAR(255),
ADD COLUMN replacement_token_id BIGINT,
ADD COLUMN parent_token_id BIGINT,
ADD COLUMN country VARCHAR(100),
ADD COLUMN city VARCHAR(100),
ADD COLUMN latitude NUMERIC(9,6),
ADD COLUMN longitude NUMERIC(9,6),
ADD COLUMN risk_score INT,
ADD COLUMN trusted_device BOOLEAN DEFAULT TRUE,
ADD COLUMN device_fingerprint VARCHAR(255);

DROP INDEX IF EXISTS idx_refresh_tokens_token;
CREATE INDEX idx_refresh_tokens_token_hash ON refresh_tokens(token_hash);
CREATE INDEX idx_refresh_tokens_token_family ON refresh_tokens(token_family);

ALTER TABLE refresh_tokens
ADD CONSTRAINT fk_refresh_tokens_replacement FOREIGN KEY (replacement_token_id) REFERENCES refresh_tokens(id) ON DELETE SET NULL,
ADD CONSTRAINT fk_refresh_tokens_parent FOREIGN KEY (parent_token_id) REFERENCES refresh_tokens(id) ON DELETE SET NULL;
