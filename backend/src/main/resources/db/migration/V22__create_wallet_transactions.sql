DROP TABLE IF EXISTS wallet_transactions CASCADE;

CREATE TABLE wallet_transactions (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    wallet_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    amount NUMERIC(19,4) NOT NULL,
    balance_after_transaction NUMERIC(19,4) NOT NULL,
    reference_id VARCHAR(100),
    remarks VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_wallet_transaction_user
        FOREIGN KEY(user_id)
        REFERENCES users(id),

    CONSTRAINT fk_wallet_transaction_wallet
        FOREIGN KEY(wallet_id)
        REFERENCES wallets(id)
);

CREATE INDEX idx_wallet_transaction_user ON wallet_transactions(user_id);
CREATE INDEX idx_wallet_transaction_created ON wallet_transactions(created_at);
