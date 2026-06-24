CREATE TABLE trades (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL UNIQUE,
    quantity INTEGER NOT NULL,
    execution_price NUMERIC(15, 4) NOT NULL,
    brokerage NUMERIC(15, 4) NOT NULL DEFAULT 0.0000,
    stt NUMERIC(15, 4) NOT NULL DEFAULT 0.0000,
    gst NUMERIC(15, 4) NOT NULL DEFAULT 0.0000,
    stamp_duty NUMERIC(15, 4) NOT NULL DEFAULT 0.0000,
    regulatory_taxes NUMERIC(15, 4) NOT NULL DEFAULT 0.0000,
    net_amount NUMERIC(15, 4) NOT NULL DEFAULT 0.0000,
    trade_status VARCHAR(20) NOT NULL DEFAULT 'EXECUTED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trades_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_trades_stock FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    CONSTRAINT fk_trades_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT,
    CONSTRAINT chk_trades_qty CHECK (quantity > 0)
);

CREATE INDEX idx_trades_user_id ON trades(user_id);
CREATE INDEX idx_trades_stock_id ON trades(stock_id);
CREATE INDEX idx_trades_order_id ON trades(order_id);
