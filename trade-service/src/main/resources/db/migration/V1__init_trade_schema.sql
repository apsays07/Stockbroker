-- =============================================
-- V1: Trade Service Schema Initialization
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

-- Replica: Stocks (synced via Kafka from market-service)
CREATE TABLE IF NOT EXISTS stocks (
    id              BIGSERIAL PRIMARY KEY,
    symbol          VARCHAR(20) NOT NULL UNIQUE,
    name            VARCHAR(200),
    current_price   NUMERIC(19,4) NOT NULL DEFAULT 0,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    market_status   VARCHAR(20) NOT NULL DEFAULT 'CLOSED',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Replica: Order Snapshots (synced via Kafka from order-service)
CREATE TABLE IF NOT EXISTS order_snapshots (
    id                  BIGSERIAL PRIMARY KEY,
    order_id            BIGINT NOT NULL,
    order_reference     VARCHAR(100) NOT NULL UNIQUE,
    user_id             UUID NOT NULL REFERENCES users(id),
    symbol              VARCHAR(20) NOT NULL,
    order_type          VARCHAR(20) NOT NULL,
    transaction_type    VARCHAR(10) NOT NULL,
    quantity            INT NOT NULL CHECK (quantity > 0),
    limit_price         NUMERIC(19,4),
    total_amount        NUMERIC(19,4),
    book_status         VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    remaining_quantity  INT NOT NULL CHECK (remaining_quantity >= 0),
    server_timestamp    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version             BIGINT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_order_snapshots_status ON order_snapshots(book_status);
CREATE INDEX idx_order_snapshots_symbol ON order_snapshots(symbol);
CREATE INDEX idx_order_snapshots_user ON order_snapshots(user_id);

-- Trade Executions (core trade records)
CREATE TABLE IF NOT EXISTS trade_executions (
    id                      BIGSERIAL PRIMARY KEY,
    transaction_reference   VARCHAR(100) NOT NULL UNIQUE,
    symbol                  VARCHAR(20) NOT NULL,
    execution_price         NUMERIC(19,4) NOT NULL CHECK (execution_price > 0),
    quantity                INT NOT NULL CHECK (quantity > 0),
    total_amount            NUMERIC(19,4) NOT NULL,
    brokerage               NUMERIC(19,4) NOT NULL DEFAULT 0 CHECK (brokerage >= 0),
    tax                     NUMERIC(19,4) NOT NULL DEFAULT 0 CHECK (tax >= 0),
    status                  VARCHAR(30) NOT NULL DEFAULT 'EXECUTED',
    version                 BIGINT NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_trade_executions_symbol ON trade_executions(symbol);
CREATE INDEX idx_trade_executions_status ON trade_executions(status);

-- Trade Matches (links a buy execution leg to a sell execution leg)
CREATE TABLE IF NOT EXISTS trade_matches (
    id                      BIGSERIAL PRIMARY KEY,
    trade_execution_id      BIGINT NOT NULL REFERENCES trade_executions(id),
    buy_leg_id              BIGINT,
    sell_leg_id             BIGINT,
    matched_quantity        INT NOT NULL CHECK (matched_quantity > 0),
    matched_price           NUMERIC(19,4) NOT NULL CHECK (matched_price > 0),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_trade_matches_execution ON trade_matches(trade_execution_id);

-- Execution Legs (individual BUY or SELL side of a match)
CREATE TABLE IF NOT EXISTS execution_legs (
    id                      BIGSERIAL PRIMARY KEY,
    trade_match_id          BIGINT NOT NULL REFERENCES trade_matches(id),
    order_snapshot_id       BIGINT NOT NULL REFERENCES order_snapshots(id),
    user_id                 UUID NOT NULL REFERENCES users(id),
    side                    VARCHAR(10) NOT NULL,
    filled_quantity         INT NOT NULL CHECK (filled_quantity > 0),
    filled_price            NUMERIC(19,4) NOT NULL CHECK (filled_price > 0),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_execution_legs_match ON execution_legs(trade_match_id);
CREATE INDEX idx_execution_legs_order ON execution_legs(order_snapshot_id);
CREATE INDEX idx_execution_legs_user ON execution_legs(user_id);

-- Trade Execution Logs (audit trail of matching engine decisions)
CREATE TABLE IF NOT EXISTS trade_execution_logs (
    id                  BIGSERIAL PRIMARY KEY,
    trade_execution_id  BIGINT REFERENCES trade_executions(id),
    order_reference     VARCHAR(100),
    action              VARCHAR(100) NOT NULL,
    details             TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Fee Configurations (database-driven dynamic fees)
CREATE TABLE IF NOT EXISTS fee_configurations (
    id              BIGSERIAL PRIMARY KEY,
    fee_type        VARCHAR(50) NOT NULL UNIQUE,
    rate            NUMERIC(10,6) NOT NULL,
    description     VARCHAR(200),
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO fee_configurations (fee_type, rate, description) VALUES
    ('BROKERAGE', 0.000500, 'Standard brokerage rate (0.05%)'),
    ('TRANSACTION_TAX', 0.000100, 'Securities Transaction Tax (0.01%)')
ON CONFLICT (fee_type) DO NOTHING;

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

-- Immutability trigger for transaction_reference
CREATE OR REPLACE FUNCTION prevent_trade_reference_update()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.transaction_reference IS DISTINCT FROM NEW.transaction_reference THEN
        RAISE EXCEPTION 'transaction_reference is immutable and cannot be updated';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_prevent_trade_reference_update
    BEFORE UPDATE ON trade_executions
    FOR EACH ROW EXECUTE FUNCTION prevent_trade_reference_update();
