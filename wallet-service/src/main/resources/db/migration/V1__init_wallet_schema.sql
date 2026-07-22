CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(100) NOT NULL,
    username VARCHAR(100) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wallets (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    available_balance NUMERIC(15, 4) NOT NULL DEFAULT 0.0000 CONSTRAINT check_available_balance_positive CHECK (available_balance >= 0.0000),
    blocked_balance NUMERIC(15, 4) NOT NULL DEFAULT 0.0000 CONSTRAINT check_blocked_balance_positive CHECK (blocked_balance >= 0.0000),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wallet_transactions (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    wallet_id BIGINT NOT NULL REFERENCES wallets(id),
    transaction_type VARCHAR(30) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL CONSTRAINT check_transaction_amount_positive CHECK (amount > 0.0000),
    balance_after_transaction NUMERIC(19, 4) NOT NULL,
    reference_id VARCHAR(100) NOT NULL UNIQUE,
    idempotency_key VARCHAR(100) UNIQUE,
    remarks VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wallet_ledger (
    id BIGSERIAL PRIMARY KEY,
    wallet_id BIGINT NOT NULL REFERENCES wallets(id),
    transaction_reference VARCHAR(100) NOT NULL,
    entry_type VARCHAR(10) NOT NULL CONSTRAINT check_entry_type CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    amount NUMERIC(19, 4) NOT NULL CONSTRAINT check_ledger_amount_positive CHECK (amount > 0.0000),
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wallet_reservations (
    id BIGSERIAL PRIMARY KEY,
    wallet_id BIGINT NOT NULL REFERENCES wallets(id),
    order_reference VARCHAR(100) NOT NULL UNIQUE,
    amount NUMERIC(19, 4) NOT NULL CONSTRAINT check_reservation_amount_positive CHECK (amount > 0.0000),
    status VARCHAR(30) NOT NULL CONSTRAINT check_reservation_status CHECK (status IN ('PENDING', 'RESERVED', 'CONFIRMED', 'RELEASED', 'EXPIRED')),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outbox_events (
    id VARCHAR(100) PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE processed_events (
    event_id VARCHAR(100) PRIMARY KEY,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shedlock (
    name VARCHAR(64) PRIMARY KEY,
    lock_until TIMESTAMP WITH TIME ZONE NOT NULL,
    locked_at TIMESTAMP WITH TIME ZONE NOT NULL,
    locked_by VARCHAR(255) NOT NULL
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(100),
    description VARCHAR(255),
    severity VARCHAR(20) NOT NULL DEFAULT 'INFO',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexing for high-performance reads
CREATE INDEX idx_wallets_user_id ON wallets(user_id);
CREATE INDEX idx_wallet_tx_user_id ON wallet_transactions(user_id);
CREATE INDEX idx_wallet_tx_reference_id ON wallet_transactions(reference_id);
CREATE INDEX idx_wallet_tx_idempotency_key ON wallet_transactions(idempotency_key);
CREATE INDEX idx_wallet_ledger_wallet_id ON wallet_ledger(wallet_id);
CREATE INDEX idx_wallet_reservations_ref ON wallet_reservations(order_reference);
CREATE INDEX idx_outbox_status_created ON outbox_events(status, created_at);

-- Database-level narrow-scope immutability triggers

CREATE OR REPLACE FUNCTION block_immutable_wallet_transaction_columns()
RETURNS TRIGGER AS $$
BEGIN
    IF (OLD.reference_id IS DISTINCT FROM NEW.reference_id OR
        OLD.user_id IS DISTINCT FROM NEW.user_id OR
        OLD.wallet_id IS DISTINCT FROM NEW.wallet_id OR
        OLD.amount IS DISTINCT FROM NEW.amount) THEN
        RAISE EXCEPTION 'Updates to immutable wallet_transaction columns (reference_id, user_id, wallet_id, amount) are forbidden.';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_block_immutable_wallet_transaction_columns
BEFORE UPDATE ON wallet_transactions
FOR EACH ROW
EXECUTE FUNCTION block_immutable_wallet_transaction_columns();


CREATE OR REPLACE FUNCTION block_immutable_wallet_ledger_columns()
RETURNS TRIGGER AS $$
BEGIN
    IF (OLD.transaction_reference IS DISTINCT FROM NEW.transaction_reference OR
        OLD.wallet_id IS DISTINCT FROM NEW.wallet_id OR
        OLD.amount IS DISTINCT FROM NEW.amount OR
        OLD.entry_type IS DISTINCT FROM NEW.entry_type) THEN
        RAISE EXCEPTION 'Updates to immutable wallet_ledger columns (transaction_reference, wallet_id, amount, entry_type) are forbidden.';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_block_immutable_wallet_ledger_columns
BEFORE UPDATE ON wallet_ledger
FOR EACH ROW
EXECUTE FUNCTION block_immutable_wallet_ledger_columns();
