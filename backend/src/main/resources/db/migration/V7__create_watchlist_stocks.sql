CREATE TABLE watchlist_stocks (
    watchlist_id BIGINT NOT NULL,
    stock_id BIGINT NOT NULL,
    PRIMARY KEY (watchlist_id, stock_id),
    CONSTRAINT fk_watchlist_stocks_watchlist FOREIGN KEY (watchlist_id) REFERENCES watchlists(id) ON DELETE CASCADE,
    CONSTRAINT fk_watchlist_stocks_stock FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE
);

CREATE INDEX idx_watchlist_stocks_watchlist ON watchlist_stocks(watchlist_id);
CREATE INDEX idx_watchlist_stocks_stock ON watchlist_stocks(stock_id);
