DROP TABLE IF EXISTS trades CASCADE;

CREATE TABLE trades (
    id BIGSERIAL PRIMARY KEY,
    trade_reference VARCHAR(50) UNIQUE NOT NULL,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    trade_type VARCHAR(20) NOT NULL,
    quantity INTEGER NOT NULL,
    price NUMERIC(19,4) NOT NULL,
    total_amount NUMERIC(19,4) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_trade_user FOREIGN KEY(user_id) REFERENCES users(id),
    CONSTRAINT fk_trade_stock FOREIGN KEY(stock_id) REFERENCES stocks(id)
);

CREATE INDEX idx_trade_user ON trades(user_id);
CREATE INDEX idx_trade_stock ON trades(stock_id);
CREATE INDEX idx_trade_created ON trades(created_at);
CREATE UNIQUE INDEX idx_trade_reference ON trades(trade_reference);
