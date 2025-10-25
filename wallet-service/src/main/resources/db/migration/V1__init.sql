-- Wallets
CREATE TABLE IF NOT EXISTS wallets (
    id         UUID PRIMARY KEY,
    account_id UUID NOT NULL UNIQUE,
    balance    NUMERIC NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_wallet_account_id
    ON wallets (account_id);


INSERT INTO wallets (id, account_id, balance)
VALUES
    ('44444444-4444-4444-4444-444444444444', '44444444-4444-4444-4444-444444444444', 500)