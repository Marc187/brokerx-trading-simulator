-- Wallets
CREATE TABLE wallets
(
    id         UUID PRIMARY KEY,
    account_id UUID        NOT NULL UNIQUE,
    balance    NUMERIC     NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_wallet_account_id
    ON wallets (account_id);


-- instrument
CREATE TABLE instruments
(
    symbol       VARCHAR(16)    NOT NULL PRIMARY KEY,
    name         VARCHAR(64)    NOT NULL,
    price        NUMERIC(18, 2) NOT NULL CHECK (price >= 0),
    tick_size    NUMERIC(10, 2) NOT NULL DEFAULT 0.01 CHECK (tick_size > 0),
    band_percent NUMERIC(5, 2)  NOT NULL DEFAULT 10.00 CHECK (band_percent > 0),
    active       BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now()
);


CREATE TABLE positions
(
    id         UUID PRIMARY KEY,
    account_id UUID        NOT NULL,
    symbol     VARCHAR(16) NOT NULL,
    quantity   BIGINT      NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);


INSERT INTO wallets (id, account_id, balance)
VALUES ('44444444-4444-4444-4444-444444444444', '44444444-4444-4444-4444-444444444444', 500),
       ('55555555-5555-5555-5555-555555555555', '55555555-5555-5555-5555-555555555555', 200);

INSERT INTO instruments (symbol, name, price, tick_size, band_percent, active)
VALUES ('AAPL', 'Apple Inc.', 175.00, 0.01, 10.00, TRUE),
       ('TSLA', 'Tesla, Inc.', 240.00, 0.01, 10.00, TRUE),
       ('MSFT', 'Microsoft Corporation', 410.00, 0.01, 10.00, TRUE),
       ('GOOGL', 'Alphabet Inc. Class A', 145.00, 0.01, 10.00, TRUE),
       ('AMZN', 'Amazon.com, Inc.', 135.00, 0.01, 10.00, TRUE) ON CONFLICT (symbol) DO NOTHING;

INSERT
INTO positions (id, account_id, symbol, quantity)
VALUES ('44444444-4444-4444-4444-444444444441', '44444444-4444-4444-4444-444444444444', 'AAPL', 150),
       ('44444444-4444-4444-4444-444444444442', '44444444-4444-4444-4444-444444444444', 'TSLA', 80),
       ('44444444-4444-4444-4444-444444444443', '44444444-4444-4444-4444-444444444444', 'MSFT', 10),
       ('44444444-4444-4444-4444-444444444444', '44444444-4444-4444-4444-444444444444', 'GOOGL', 30),
       ('44444444-4444-4444-4444-444444444445', '44444444-4444-4444-4444-444444444444', 'AMZN', 0);