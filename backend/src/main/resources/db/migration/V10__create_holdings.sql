CREATE TABLE holdings (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    average_buy_price NUMERIC(15, 4) NOT NULL,
    invested_amount NUMERIC(15, 4) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_holdings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_holdings_stock FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    CONSTRAINT uq_user_stock UNIQUE (user_id, stock_id),
    CONSTRAINT chk_holdings_qty CHECK (quantity >= 0)
);

CREATE INDEX idx_holdings_user_id ON holdings(user_id);
CREATE INDEX idx_holdings_stock_id ON holdings(stock_id);
