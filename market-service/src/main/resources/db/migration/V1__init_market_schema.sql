CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE stocks (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    company_name VARCHAR(255) NOT NULL,
    sector VARCHAR(100),
    exchange VARCHAR(20) NOT NULL,
    market_cap NUMERIC(20, 2),
    current_price NUMERIC(15, 4) NOT NULL,
    pe_ratio NUMERIC(10, 2),
    week_52_high NUMERIC(15, 4),
    week_52_low NUMERIC(15, 4),
    previous_close NUMERIC(15, 4) NOT NULL DEFAULT 0.0,
    day_high NUMERIC(15, 4) NOT NULL DEFAULT 0.0,
    day_low NUMERIC(15, 4) NOT NULL DEFAULT 0.0,
    volume BIGINT NOT NULL DEFAULT 0,
    market_status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_stocks_symbol ON stocks(symbol);
CREATE INDEX idx_stocks_company_name ON stocks(company_name);

CREATE TABLE stock_price_history (
    id BIGSERIAL PRIMARY KEY,
    stock_id BIGINT NOT NULL,
    open_price NUMERIC(15, 4) NOT NULL,
    high_price NUMERIC(15, 4) NOT NULL,
    low_price NUMERIC(15, 4) NOT NULL,
    close_price NUMERIC(15, 4) NOT NULL,
    volume BIGINT NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_history_stock FOREIGN KEY(stock_id) REFERENCES stocks(id) ON DELETE CASCADE
);

CREATE INDEX idx_stock_history_stock_time ON stock_price_history(stock_id, recorded_at);

CREATE TABLE watchlists (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_watchlist_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_watchlist_stock FOREIGN KEY(stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    CONSTRAINT uk_watchlist_user_stock UNIQUE(user_id, stock_id)
);

CREATE INDEX idx_watchlists_user_id ON watchlists(user_id);
CREATE INDEX idx_watchlists_stock_id ON watchlists(stock_id);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    aggregate_type VARCHAR(255) NOT NULL,
    aggregate_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    event_class VARCHAR(500) NOT NULL,
    payload JSONB NOT NULL,
    headers JSONB,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    retry_count INT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP,
    next_retry_at TIMESTAMP,
    last_error TEXT
);

CREATE INDEX idx_outbox_status ON outbox_events(status);
CREATE INDEX idx_outbox_created_at ON outbox_events(created_at);
CREATE INDEX idx_outbox_status_created ON outbox_events(status, created_at);

CREATE TABLE processed_events (
    event_id VARCHAR(255) PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shedlock (
    name VARCHAR(64) PRIMARY KEY,
    lock_until TIMESTAMP WITH TIME ZONE,
    locked_at TIMESTAMP WITH TIME ZONE,
    locked_by VARCHAR(255)
);
