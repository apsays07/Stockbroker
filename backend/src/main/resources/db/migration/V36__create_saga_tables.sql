CREATE TABLE saga_instances (
    id UUID PRIMARY KEY,
    saga_id VARCHAR(255) NOT NULL UNIQUE,
    saga_type VARCHAR(100) NOT NULL,
    order_id BIGINT,
    user_id UUID,
    current_step VARCHAR(255),
    current_event VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    compensation_status VARCHAR(50) NOT NULL DEFAULT 'NOT_REQUIRED',
    started_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    total_retry_count INT NOT NULL DEFAULT 0,
    failure_reason TEXT,
    last_error TEXT,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE saga_steps (
    id UUID PRIMARY KEY,
    saga_id VARCHAR(255) NOT NULL,
    step_name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    retries INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    duration_ms BIGINT,
    compensation_event VARCHAR(255),
    failure_reason TEXT,
    last_error TEXT,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE saga_audit_log (
    id UUID PRIMARY KEY,
    saga_id VARCHAR(255) NOT NULL,
    step_name VARCHAR(255),
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    event_name VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reason TEXT,
    trace_id VARCHAR(255),
    span_id VARCHAR(255)
);

CREATE INDEX idx_saga_instances_saga_id ON saga_instances(saga_id);
CREATE INDEX idx_saga_steps_saga_id ON saga_steps(saga_id);
CREATE INDEX idx_saga_audit_log_saga_id ON saga_audit_log(saga_id);

-- Add tracking fields to trades for precise compensation lookups
ALTER TABLE trades ADD COLUMN order_id BIGINT;
ALTER TABLE trades ADD COLUMN order_reference VARCHAR(50);
CREATE INDEX idx_trades_order_id ON trades(order_id);
