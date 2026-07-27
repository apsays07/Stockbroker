-- =============================================
-- V1: Notification Service Schema Initialization
-- =============================================

-- Replica: Users (synced via Kafka from user-service)
CREATE TABLE IF NOT EXISTS users (
    id          UUID PRIMARY KEY,
    email       VARCHAR(100) NOT NULL,
    username    VARCHAR(100) NOT NULL,
    first_name  VARCHAR(100),
    last_name   VARCHAR(100),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Notification Templates
CREATE TABLE IF NOT EXISTS notification_templates (
    id              BIGSERIAL PRIMARY KEY,
    tenant_id       VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    template_key    VARCHAR(100) NOT NULL,
    version         INT NOT NULL DEFAULT 1,
    subject_format  VARCHAR(300),
    body_content    TEXT NOT NULL,
    channel         VARCHAR(30) NOT NULL,
    locale          VARCHAR(10) NOT NULL DEFAULT 'en_US',
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_template_key_version_locale UNIQUE (tenant_id, template_key, version, locale)
);

-- Default notification templates seeding
INSERT INTO notification_templates (template_key, version, subject_format, body_content, channel, locale) VALUES
    ('ORDER_CREATED', 1, 'Order Confirmation: {symbol}', 'Your order to {direction} {quantity} shares of {symbol} at {price} has been received.', 'EMAIL', 'en_US'),
    ('TRADE_EXECUTED', 1, 'Trade Executed: {symbol}', 'Trade executed for {quantity} shares of {symbol} at price {executionPrice}. Reference: {tradeReference}', 'EMAIL', 'en_US'),
    ('OTP_VERIFICATION', 1, 'RiseUp Security OTP Code', 'Your verification OTP is {otpCode}. It expires in 5 minutes.', 'SMS', 'en_US')
ON CONFLICT DO NOTHING;

-- User Notification Preferences
CREATE TABLE IF NOT EXISTS notification_preferences (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    user_id             UUID NOT NULL REFERENCES users(id),
    channel             VARCHAR(30) NOT NULL,
    category            VARCHAR(50) NOT NULL,
    enabled             BOOLEAN NOT NULL DEFAULT TRUE,
    quiet_hours_start   VARCHAR(5), -- HH:mm format
    quiet_hours_end     VARCHAR(5), -- HH:mm format
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_user_channel_category UNIQUE (tenant_id, user_id, channel, category)
);

-- Master Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    event_id            VARCHAR(100),
    user_id             UUID NOT NULL REFERENCES users(id),
    channel             VARCHAR(30) NOT NULL,
    priority            VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    recipient           VARCHAR(200) NOT NULL,
    subject             VARCHAR(300),
    content             TEXT NOT NULL,
    notification_hash   VARCHAR(128) NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    read_status         BOOLEAN NOT NULL DEFAULT FALSE,
    retry_count         INT NOT NULL DEFAULT 0,
    max_retries         INT NOT NULL DEFAULT 5,
    next_retry_at       TIMESTAMPTZ,
    expires_at          TIMESTAMPTZ,
    scheduled_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version             BIGINT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_notification_dedup UNIQUE (tenant_id, user_id, event_id, channel, notification_hash)
);

CREATE INDEX idx_notifications_status ON notifications(status);
CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_notifications_priority ON notifications(priority);
CREATE INDEX idx_notifications_scheduled ON notifications(scheduled_at);

-- Notification Attachments Metadata Table
CREATE TABLE IF NOT EXISTS notification_attachments (
    id                  BIGSERIAL PRIMARY KEY,
    notification_id     BIGINT NOT NULL REFERENCES notifications(id),
    attachment_name     VARCHAR(200) NOT NULL,
    content_type        VARCHAR(100) NOT NULL,
    size_bytes          BIGINT NOT NULL,
    storage_uri         VARCHAR(500) NOT NULL,
    expires_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_attachments_notification ON notification_attachments(notification_id);

-- Delivery Attempts Audit Log
CREATE TABLE IF NOT EXISTS delivery_attempts (
    id                  BIGSERIAL PRIMARY KEY,
    notification_id     BIGINT NOT NULL REFERENCES notifications(id),
    channel             VARCHAR(30) NOT NULL,
    provider_name       VARCHAR(100) NOT NULL,
    status              VARCHAR(30) NOT NULL,
    error_message       TEXT,
    latency_ms          BIGINT NOT NULL DEFAULT 0,
    attempted_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_delivery_attempts_notification ON delivery_attempts(notification_id);

-- Processed Events (consumer idempotency)
CREATE TABLE IF NOT EXISTS processed_events (
    event_id        VARCHAR(100) PRIMARY KEY,
    event_type      VARCHAR(100) NOT NULL,
    processed_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Outbox Events (transactional outbox pattern)
CREATE TABLE IF NOT EXISTS outbox_events (
    id              VARCHAR(100) PRIMARY KEY,
    aggregate_type  VARCHAR(100) NOT NULL,
    aggregate_id    VARCHAR(100) NOT NULL,
    event_type      VARCHAR(100) NOT NULL,
    payload         TEXT NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at    TIMESTAMPTZ
);

CREATE INDEX idx_outbox_events_status ON outbox_events(status);

-- Audit Logs
CREATE TABLE IF NOT EXISTS audit_logs (
    id              BIGSERIAL PRIMARY KEY,
    entity_type     VARCHAR(100) NOT NULL,
    entity_id       VARCHAR(100),
    action          VARCHAR(100) NOT NULL,
    performed_by    VARCHAR(100),
    details         TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ShedLock (distributed scheduler locking)
CREATE TABLE IF NOT EXISTS shedlock (
    name        VARCHAR(64) PRIMARY KEY,
    lock_until  TIMESTAMPTZ NOT NULL,
    locked_at   TIMESTAMPTZ NOT NULL,
    locked_by   VARCHAR(255) NOT NULL
);
