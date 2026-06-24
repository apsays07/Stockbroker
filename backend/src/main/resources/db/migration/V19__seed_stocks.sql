-- Alter stocks table to support enhanced market metrics
ALTER TABLE stocks ADD COLUMN previous_close NUMERIC(15, 4) NOT NULL DEFAULT 0.0;
ALTER TABLE stocks ADD COLUMN day_high NUMERIC(15, 4) NOT NULL DEFAULT 0.0;
ALTER TABLE stocks ADD COLUMN day_low NUMERIC(15, 4) NOT NULL DEFAULT 0.0;
ALTER TABLE stocks ADD COLUMN volume BIGINT NOT NULL DEFAULT 0;
ALTER TABLE stocks ADD COLUMN market_status VARCHAR(20) NOT NULL DEFAULT 'OPEN';

-- Add indexes for optimized search performance
CREATE INDEX IF NOT EXISTS idx_stock_symbol ON stocks(symbol);
CREATE INDEX IF NOT EXISTS idx_stock_company_name ON stocks(company_name);

-- Seed stock data with realistic values
INSERT INTO stocks (symbol, company_name, sector, exchange, market_cap, current_price, previous_close, day_high, day_low, volume, is_active, market_status) VALUES
('RELIANCE', 'Reliance Industries Limited', 'Energy', 'NSE', 1800000.00, 2450.00, 2440.00, 2465.00, 2435.00, 5000000, TRUE, 'OPEN'),
('TCS', 'Tata Consultancy Services Limited', 'Technology', 'NSE', 1300000.00, 3950.00, 3940.00, 3970.00, 3920.00, 2000000, TRUE, 'OPEN'),
('INFY', 'Infosys Limited', 'Technology', 'NSE', 600000.00, 1420.00, 1430.00, 1445.00, 1410.00, 3000000, TRUE, 'OPEN'),
('HDFCBANK', 'HDFC Bank Limited', 'Financial Services', 'NSE', 950000.00, 1600.00, 1590.00, 1615.00, 1585.00, 8000000, TRUE, 'OPEN'),
('ICICIBANK', 'ICICI Bank Limited', 'Financial Services', 'NSE', 700000.00, 950.00, 940.00, 960.00, 935.00, 6000000, TRUE, 'OPEN'),
('SBIN', 'State Bank of India', 'Financial Services', 'NSE', 500000.00, 570.00, 575.00, 580.00, 565.00, 12000000, TRUE, 'OPEN'),
('LT', 'Larsen & Toubro Limited', 'Construction', 'NSE', 400000.00, 2900.00, 2880.00, 2920.00, 2870.00, 1500000, TRUE, 'OPEN'),
('ITC', 'ITC Limited', 'Consumer Goods', 'NSE', 550000.00, 440.00, 442.00, 445.00, 438.00, 10000000, TRUE, 'OPEN'),
('BHARTIARTL', 'Bharti Airtel Limited', 'Telecom', 'NSE', 480000.00, 870.00, 865.00, 878.00, 860.00, 4000000, TRUE, 'OPEN'),
('ASIANPAINT', 'Asian Paints Limited', 'Consumer Goods', 'NSE', 320000.00, 3100.00, 3120.00, 3140.00, 3080.00, 800000, TRUE, 'OPEN')
ON CONFLICT (symbol) DO UPDATE SET
    current_price = EXCLUDED.current_price,
    previous_close = EXCLUDED.previous_close,
    day_high = EXCLUDED.day_high,
    day_low = EXCLUDED.day_low,
    volume = EXCLUDED.volume,
    is_active = EXCLUDED.is_active,
    market_status = EXCLUDED.market_status;
