-- =============================================
-- V1: Report Service Schema Initialization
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

-- Report Templates
CREATE TABLE IF NOT EXISTS report_templates (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    template_key        VARCHAR(100) NOT NULL,
    version             INT NOT NULL DEFAULT 1,
    locale              VARCHAR(10) NOT NULL DEFAULT 'en_US',
    status              VARCHAR(30) NOT NULL DEFAULT 'PUBLISHED',
    approved_by         VARCHAR(100),
    header_logo_uri     VARCHAR(500),
    watermark_text      VARCHAR(200),
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_template_key_version_locale UNIQUE (tenant_id, template_key, version, locale)
);

-- Default report templates seeding
INSERT INTO report_templates (template_key, version, locale, status, watermark_text) VALUES
    ('TRADE_HISTORY', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('HOLDINGS', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('PORTFOLIO_SUMMARY', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('PORTFOLIO_PERFORMANCE', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('DAILY_STATEMENT', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('MONTHLY_STATEMENT', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('YEARLY_STATEMENT', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('WALLET_LEDGER', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('TAX_SUMMARY', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('CAPITAL_GAIN', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL'),
    ('CONTRACT_NOTE', 1, 'en_US', 'PUBLISHED', 'RISEUP CONFIDENTIAL')
ON CONFLICT DO NOTHING;

-- Master Reports Table
CREATE TABLE IF NOT EXISTS reports (
    id                      VARCHAR(100) PRIMARY KEY,
    tenant_id               VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    user_id                 UUID NOT NULL REFERENCES users(id),
    report_type             VARCHAR(50) NOT NULL,
    format                  VARCHAR(20) NOT NULL,
    storage_uri             VARCHAR(500) NOT NULL,
    checksum_sha256         VARCHAR(128) NOT NULL,
    size_bytes              BIGINT NOT NULL DEFAULT 0,
    template_version        INT NOT NULL DEFAULT 1,
    generator_version       VARCHAR(20) NOT NULL DEFAULT '1.0',
    schema_version          VARCHAR(20) NOT NULL DEFAULT '1.0',
    generation_duration_ms  BIGINT NOT NULL DEFAULT 0,
    snapshot_timestamp      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at              TIMESTAMPTZ,
    status                  VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reports_tenant_user ON reports(tenant_id, user_id);
CREATE INDEX idx_reports_status ON reports(status);
CREATE INDEX idx_reports_expires ON reports(expires_at);

-- Report Processing Jobs Queue
CREATE TABLE IF NOT EXISTS report_jobs (
    id                  VARCHAR(100) PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    user_id             UUID NOT NULL REFERENCES users(id),
    report_type         VARCHAR(50) NOT NULL,
    format              VARCHAR(20) NOT NULL,
    priority            VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    status              VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    snapshot_timestamp  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    retry_count         INT NOT NULL DEFAULT 0,
    max_retries         INT NOT NULL DEFAULT 5,
    next_retry_at       TIMESTAMPTZ,
    error_message       TEXT,
    version             BIGINT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_jobs_status ON report_jobs(status);
CREATE INDEX idx_jobs_priority ON report_jobs(priority);
CREATE INDEX idx_jobs_next_retry ON report_jobs(next_retry_at);

-- Report Download History Audit Trail
CREATE TABLE IF NOT EXISTS report_download_history (
    id                  BIGSERIAL PRIMARY KEY,
    report_id           VARCHAR(100) NOT NULL REFERENCES reports(id),
    downloaded_by       VARCHAR(100) NOT NULL,
    download_outcome    VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    failure_reason      VARCHAR(200),
    revocation_reason   VARCHAR(200),
    client_ip           VARCHAR(50),
    user_agent          VARCHAR(300),
    downloaded_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_download_history_report ON report_download_history(report_id);

-- Report Archive Migration Tracking
CREATE TABLE IF NOT EXISTS report_archive (
    id                  BIGSERIAL PRIMARY KEY,
    report_id           VARCHAR(100) NOT NULL REFERENCES reports(id),
    archive_tier        VARCHAR(30) NOT NULL DEFAULT 'GLACIER',
    checksum_sha256     VARCHAR(128) NOT NULL,
    archived_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    requested_by        VARCHAR(100),
    requested_at        TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    restoration_status  VARCHAR(30) NOT NULL DEFAULT 'ARCHIVED'
);

CREATE INDEX idx_archive_report ON report_archive(report_id);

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
