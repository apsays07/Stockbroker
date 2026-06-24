CREATE TABLE stock_price_history (
    id BIGSERIAL PRIMARY KEY,
    stock_id BIGINT NOT NULL,
    open_price NUMERIC(15, 4) NOT NULL,
    high_price NUMERIC(15, 4) NOT NULL,
    low_price NUMERIC(15, 4) NOT NULL,
    close_price NUMERIC(15, 4) NOT NULL,
    volume BIGINT NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_history_stock
    FOREIGN KEY(stock_id)
    REFERENCES stocks(id)
);

CREATE INDEX idx_stock_history_stock_time
ON stock_price_history(stock_id, recorded_at);
