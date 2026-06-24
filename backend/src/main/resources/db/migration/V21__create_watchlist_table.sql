DROP TABLE IF EXISTS watchlist_stocks CASCADE;
DROP TABLE IF EXISTS watchlists CASCADE;

CREATE TABLE watchlists (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_watchlist_user
        FOREIGN KEY(user_id)
        REFERENCES users(id),

    CONSTRAINT fk_watchlist_stock
        FOREIGN KEY(stock_id)
        REFERENCES stocks(id),

    CONSTRAINT uk_watchlist_user_stock
        UNIQUE(user_id, stock_id)
);

CREATE INDEX idx_watchlist_user ON watchlists(user_id);
CREATE INDEX idx_watchlist_stock ON watchlists(stock_id);
