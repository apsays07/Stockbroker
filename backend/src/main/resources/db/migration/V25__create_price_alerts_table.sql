CREATE TABLE price_alerts (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    stock_id BIGINT NOT NULL,
    target_price NUMERIC(19,4) NOT NULL,
    alert_type VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    triggered BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_alert_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_stock FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE
);

CREATE INDEX idx_alert_user ON price_alerts(user_id);
CREATE INDEX idx_alert_stock ON price_alerts(stock_id);
CREATE INDEX idx_alert_active ON price_alerts(is_active, triggered);

CREATE UNIQUE INDEX uk_price_alert_unique ON price_alerts (
    user_id,
    stock_id,
    target_price,
    alert_type,
    triggered
);
