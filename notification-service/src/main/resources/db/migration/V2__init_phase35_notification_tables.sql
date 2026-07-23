-- =============================================
-- V2: Phase 35 Notification Service Tables & Seeds
-- =============================================

-- Add category, notification_sequence, read_at to notifications table if not exists
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS category VARCHAR(50) NOT NULL DEFAULT 'GENERAL';
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS notification_sequence BIGINT NOT NULL DEFAULT 1;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS read_at TIMESTAMPTZ;

-- Notification Delivery Attempts with Provider Metadata
CREATE TABLE IF NOT EXISTS notification_delivery (
    id                  BIGSERIAL PRIMARY KEY,
    notification_id     BIGINT NOT NULL REFERENCES notifications(id),
    channel             VARCHAR(30) NOT NULL,
    provider_name       VARCHAR(100) NOT NULL,
    provider_message_id VARCHAR(255),
    provider_status_code INT,
    provider_response   TEXT,
    status              VARCHAR(30) NOT NULL,
    error_message       TEXT,
    latency_ms          BIGINT NOT NULL DEFAULT 0,
    attempted_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_delivery_notification ON notification_delivery(notification_id);
CREATE INDEX IF NOT EXISTS idx_delivery_status ON notification_delivery(status);

-- Notification Retry Queue Tracking
CREATE TABLE IF NOT EXISTS notification_retry (
    id                  BIGSERIAL PRIMARY KEY,
    notification_id     BIGINT NOT NULL REFERENCES notifications(id),
    retry_count         INT NOT NULL DEFAULT 0,
    max_retries         INT NOT NULL DEFAULT 5,
    next_retry_at       TIMESTAMPTZ NOT NULL,
    last_error          TEXT,
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_retry_status_next ON notification_retry(status, next_retry_at);

-- Notification Archive Storage Table
CREATE TABLE IF NOT EXISTS notification_archive (
    id                  BIGSERIAL PRIMARY KEY,
    notification_id     BIGINT NOT NULL,
    user_id             UUID NOT NULL,
    channel             VARCHAR(30) NOT NULL,
    category            VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    subject             VARCHAR(300),
    content             TEXT NOT NULL,
    archived_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    checksum_sha256     VARCHAR(64) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_archive_user ON notification_archive(user_id);

-- Additional Seed Templates for Phase 35
INSERT INTO notification_templates (tenant_id, template_key, version, subject_format, body_content, channel, locale, is_active) VALUES
    ('riseup-enterprise', 'ORDER_EXECUTED', 1, 'Order Executed: {symbol}', 'Your order to {direction} {quantity} shares of {symbol} executed at ${executionPrice}.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'ORDER_CANCELLED', 1, 'Order Cancelled: {symbol}', 'Your order for {symbol} has been cancelled.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'TRADE_COMPLETED', 1, 'Trade Completed: {symbol}', 'Trade #{tradeReference} for {symbol} has completed settlement.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'FUNDS_ADDED', 1, 'Funds Deposited', '${amount} has been successfully added to your wallet.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'PORTFOLIO_UPDATED', 1, 'Portfolio Balance Update', 'Your portfolio value has been updated. Total: ${totalValue}.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'IPO_ALLOTTED', 1, 'IPO Allotment Confirmed: {symbol}', 'Congratulations! You received {sharesAllotted} shares of {symbol} at ${pricePerShare}.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'REPORT_COMPLETED', 1, 'Financial Report Ready', 'Your {reportType} report is ready for download.', 'IN_APP', 'en_US', true),
    ('riseup-enterprise', 'PRICE_ALERT_TRIGGERED', 1, 'Price Alert: {symbol}', '{symbol} reached your target price of ${targetPrice} (Current: ${currentPrice}).', 'IN_APP', 'en_US', true)
ON CONFLICT DO NOTHING;
