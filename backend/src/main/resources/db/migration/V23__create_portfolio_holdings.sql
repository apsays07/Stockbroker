DROP TABLE IF EXISTS holdings CASCADE;
DROP TABLE IF EXISTS portfolio_holdings CASCADE;

CREATE TABLE portfolio_holdings (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    average_price NUMERIC(19,4) NOT NULL,
    invested_value NUMERIC(19,4) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_portfolio_user FOREIGN KEY(user_id) REFERENCES users(id),
    CONSTRAINT fk_portfolio_stock FOREIGN KEY(stock_id) REFERENCES stocks(id),
    CONSTRAINT uk_portfolio_user_stock UNIQUE(user_id, stock_id)
);

CREATE INDEX idx_portfolio_user ON portfolio_holdings(user_id);
CREATE INDEX idx_portfolio_stock ON portfolio_holdings(stock_id);
