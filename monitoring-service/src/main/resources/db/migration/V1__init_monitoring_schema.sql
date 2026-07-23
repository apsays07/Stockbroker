-- =============================================
-- V1: Phase 36 Monitoring & Observability Schema
-- =============================================

CREATE TABLE IF NOT EXISTS alert_rules (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    rule_name           VARCHAR(150) NOT NULL UNIQUE,
    service_name        VARCHAR(100) NOT NULL,
    metric_name         VARCHAR(150) NOT NULL,
    comparator          VARCHAR(10) NOT NULL,
    threshold_value     DOUBLE PRECISION NOT NULL,
    duration_seconds    INT NOT NULL DEFAULT 300,
    severity            VARCHAR(20) NOT NULL,
    version             INT NOT NULL DEFAULT 1,
    is_enabled          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS incident_history (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    incident_number     VARCHAR(50) NOT NULL UNIQUE,
    title               VARCHAR(250) NOT NULL,
    service_name        VARCHAR(100) NOT NULL,
    severity            VARCHAR(20) NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    assigned_to         VARCHAR(100),
    root_cause          TEXT,
    opened_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    closed_at           TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS alert_history (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    rule_id             BIGINT REFERENCES alert_rules(id),
    incident_id         BIGINT REFERENCES incident_history(id) ON DELETE SET NULL,
    alert_name          VARCHAR(150) NOT NULL,
    service_name        VARCHAR(100) NOT NULL,
    severity            VARCHAR(20) NOT NULL,
    status              VARCHAR(30) NOT NULL,
    summary             VARCHAR(500) NOT NULL,
    details_json        TEXT,
    triggered_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at         TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_alert_svc_status ON alert_history(service_name, status);
CREATE INDEX IF NOT EXISTS idx_alert_incident ON alert_history(incident_id);

CREATE TABLE IF NOT EXISTS incident_alert_mapping (
    incident_id         BIGINT NOT NULL REFERENCES incident_history(id) ON DELETE CASCADE,
    alert_id            BIGINT NOT NULL REFERENCES alert_history(id) ON DELETE CASCADE,
    PRIMARY KEY (incident_id, alert_id)
);

CREATE TABLE IF NOT EXISTS business_metrics (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    metric_category     VARCHAR(50) NOT NULL,
    metric_key          VARCHAR(100) NOT NULL,
    numeric_value       NUMERIC(18, 4) NOT NULL DEFAULT 0,
    metadata_json       TEXT,
    recorded_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_biz_metrics_cat_ts ON business_metrics(metric_category, recorded_at DESC);

CREATE TABLE IF NOT EXISTS service_health (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    service_name        VARCHAR(100) NOT NULL UNIQUE,
    status              VARCHAR(20) NOT NULL,
    health_score        INT NOT NULL DEFAULT 100,
    details_json        TEXT,
    last_check_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS dashboard_snapshot (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    dashboard_name      VARCHAR(100) NOT NULL,
    time_window         VARCHAR(20) NOT NULL,
    snapshot_json       TEXT NOT NULL,
    generated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS sla_records (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    service_name        VARCHAR(100) NOT NULL,
    period_start        TIMESTAMPTZ NOT NULL,
    period_end          TIMESTAMPTZ NOT NULL,
    availability_pct    NUMERIC(6, 3) NOT NULL,
    p95_latency_ms      DOUBLE PRECISION NOT NULL,
    p99_latency_ms      DOUBLE PRECISION NOT NULL,
    error_rate_pct      NUMERIC(6, 3) NOT NULL,
    sla_met             BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_sla_svc_period ON sla_records(service_name, period_start);

CREATE TABLE IF NOT EXISTS trace_summary (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    trace_id            VARCHAR(64) NOT NULL UNIQUE,
    root_service        VARCHAR(100) NOT NULL,
    operation_name      VARCHAR(200) NOT NULL,
    total_duration_ms   BIGINT NOT NULL,
    span_count          INT NOT NULL,
    has_error           BOOLEAN NOT NULL DEFAULT FALSE,
    recorded_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS metric_aggregation (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           VARCHAR(100) NOT NULL DEFAULT 'riseup-enterprise',
    service_name        VARCHAR(100) NOT NULL,
    metric_key          VARCHAR(100) NOT NULL,
    time_granularity    VARCHAR(20) NOT NULL,
    avg_value           DOUBLE PRECISION NOT NULL,
    max_value           DOUBLE PRECISION NOT NULL,
    min_value           DOUBLE PRECISION NOT NULL,
    sample_count        BIGINT NOT NULL,
    bucket_start        TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS processed_events (
    event_id            VARCHAR(100) PRIMARY KEY,
    event_type          VARCHAR(100) NOT NULL,
    processed_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id                  VARCHAR(100) PRIMARY KEY,
    aggregate_type      VARCHAR(100) NOT NULL,
    aggregate_id        VARCHAR(100) NOT NULL,
    event_type          VARCHAR(100) NOT NULL,
    payload             TEXT NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at        TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id                  BIGSERIAL PRIMARY KEY,
    entity_type         VARCHAR(100) NOT NULL,
    entity_id           VARCHAR(100),
    action              VARCHAR(100) NOT NULL,
    performed_by        VARCHAR(100),
    details             TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS shedlock (
    name                VARCHAR(64) NOT NULL PRIMARY KEY,
    lock_until          TIMESTAMPTZ NOT NULL,
    locked_at           TIMESTAMPTZ NOT NULL,
    locked_by           VARCHAR(255) NOT NULL
);

-- Seed Initial Alert Rules
INSERT INTO alert_rules (rule_name, service_name, metric_name, comparator, threshold_value, duration_seconds, severity)
VALUES
('HighErrorRate_OrderService', 'order-service', 'http.server.requests.5xx', 'GT', 5.0, 300, 'CRITICAL'),
('HighP95Latency_TradeService', 'trade-service', 'http.server.requests.latency.p95', 'GT', 500.0, 300, 'WARNING'),
('WalletDbConnectionExhaustion', 'wallet-service', 'hikaricp.connections.active', 'GT', 45.0, 180, 'CRITICAL')
ON CONFLICT (rule_name) DO NOTHING;
