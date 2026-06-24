CREATE TABLE ipo_subscriptions (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    ipo_id BIGINT NOT NULL,
    shares_bid INTEGER NOT NULL DEFAULT 0,
    price_bid NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    lots INTEGER NOT NULL DEFAULT 1,
    application_amount NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    allotted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ipo_subscriptions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ipo_subscriptions_ipo FOREIGN KEY (ipo_id) REFERENCES ipos(id) ON DELETE CASCADE,
    CONSTRAINT uq_user_ipo UNIQUE (user_id, ipo_id)
);

CREATE INDEX idx_ipo_subscriptions_user_id ON ipo_subscriptions(user_id);
CREATE INDEX idx_ipo_subscriptions_ipo_id ON ipo_subscriptions(ipo_id);
