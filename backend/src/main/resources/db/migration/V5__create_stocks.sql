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
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_stock_company_name ON stocks(company_name);
CREATE INDEX idx_stocks_symbol ON stocks(symbol);
