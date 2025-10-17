CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS accounts
(
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    activated_at  TIMESTAMP    NULL,
    verification_token         VARCHAR(255) NULL,
    verification_expires_at    TIMESTAMP    NULL,

    CONSTRAINT accounts_status_chk
        CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED'))
);

-- Wallets
CREATE TABLE IF NOT EXISTS wallets (
    id         UUID PRIMARY KEY,
    account_id UUID NOT NULL UNIQUE REFERENCES accounts(id) ON DELETE CASCADE,
    balance    NUMERIC NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- -- Transactions
-- CREATE TABLE IF NOT EXISTS wallet_transactions (
--     id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
--     wallet_id       UUID NOT NULL REFERENCES wallets(id) ON DELETE CASCADE,
--     amount          NUMERIC NOT NULL CHECK (amount > 0),
--     status          wallet_tx_status NOT NULL DEFAULT 'PENDING',
--     idempotency_key VARCHAR(128),
--     created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
--     settled_at      TIMESTAMPTZ,
--
--     CONSTRAINT wallet_transactions_idempotency_key_uk UNIQUE (idempotency_key)
-- );

-- CREATE TABLE audit_logs (
--     id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
--     account_id      UUID REFERENCES accounts(id),
--     action          VARCHAR(100) NOT NULL,
--     details         JSONB,
--     created_at      TIMESTAMP DEFAULT NOW()
-- );

CREATE INDEX IF NOT EXISTS idx_accounts_email
    ON accounts (email);

CREATE INDEX IF NOT EXISTS idx_accounts_verification_token
    ON accounts (verification_token);

-- CREATE INDEX IF NOT EXISTS idx_wallet_tx_wallet_created
--     ON wallet_transactions (wallet_id, created_at DESC);


INSERT INTO accounts (id, email, password_hash, first_name, last_name, status, activated_at)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'alice.active@demo.local', 'hash_active', 'Alice', 'Active', 'ACTIVE', NOW() - INTERVAL '5 days'),
    ('22222222-2222-2222-2222-222222222222', 'paul.pending@demo.local', 'hash_pending', 'Paul', 'Pending', 'PENDING', NULL),
    ('33333333-3333-3333-3333-333333333333', 'rachel.rejected@demo.local', 'hash_rejected', 'Rachel', 'Rejected', 'REJECTED', NOW() - INTERVAL '2 days'),
    ('44444444-4444-4444-4444-444444444444', 'demo-2559@example.test', 'disabled_demo_account', 'Demo', 'Investor', 'ACTIVE', NOW() - INTERVAL '2 days');

INSERT INTO wallets (id, account_id, balance)
VALUES
    ('44444444-4444-4444-4444-444444444444', '44444444-4444-4444-4444-444444444444', 500)