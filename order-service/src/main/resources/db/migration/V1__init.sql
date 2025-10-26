-- instrument
CREATE TABLE instruments
(
    symbol       VARCHAR(16)    NOT NULL PRIMARY KEY,
    name         VARCHAR(64)    NOT NULL,
    price        NUMERIC(18, 2) NOT NULL CHECK (price >= 0),
    tick_size    NUMERIC(10, 4) NOT NULL DEFAULT 0.01 CHECK (tick_size > 0),
    band_percent NUMERIC(5, 2)  NOT NULL DEFAULT 10.00 CHECK (band_percent > 0),
    active       BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now()
);


CREATE TABLE orders
(
    id              UUID PRIMARY KEY,
    client_order_id UUID        NOT NULL,
    account_id      UUID        NOT NULL,
    symbol          VARCHAR(16) NOT NULL REFERENCES instruments (symbol),
    side            VARCHAR(8)  NOT NULL,
    type            VARCHAR(8)  NOT NULL,
    tif             VARCHAR(8)  NOT NULL,
    quantity        BIGINT      NOT NULL CHECK (quantity > 0),
    limit_price     NUMERIC(18, 2),
    status          TEXT        NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (account_id, client_order_id),
    CHECK (
        (type = 'LIMIT' AND limit_price IS NOT NULL AND limit_price > 0)
            OR
        (type = 'MARKET' AND limit_price IS NULL)
        )
);

CREATE INDEX idx_orders_account ON orders (account_id, created_at DESC);
CREATE INDEX idx_orders_instrument ON orders (symbol, created_at DESC);


INSERT INTO instruments (symbol, name, price, tick_size, band_percent, active)
VALUES ('AAPL', 'Apple Inc.', 175.00, 0.01, 10.00, TRUE),
       ('TSLA', 'Tesla, Inc.', 240.00, 0.01, 10.00, TRUE),
       ('MSFT', 'Microsoft Corporation', 410.00, 0.01, 10.00, TRUE),
       ('GOOGL', 'Alphabet Inc. Class A', 145.00, 0.01, 10.00, TRUE),
       ('AMZN', 'Amazon.com, Inc.', 135.00, 0.01, 10.00, TRUE) ON CONFLICT (symbol) DO NOTHING;

INSERT INTO orders (id, client_order_id, account_id, symbol, side, type, tif, quantity, limit_price, status)
VALUES ('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1',
        '44444444-4444-4444-4444-444444444444', 'AAPL', 'BUY', 'LIMIT', 'DAY', 100, 175.50, 'NEW'),
       ('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbb2',
        '44444444-4444-4444-4444-444444444444', 'TSLA', 'SELL', 'LIMIT', 'DAY', 50, 245.00, 'NEW'),
       ('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaaa3', 'bbbbbbb3-bbbb-bbbb-bbbb-bbbbbbbbbbb3',
        '44444444-4444-4444-4444-444444444444', 'MSFT', 'BUY', 'MARKET', 'DAY', 20, NULL, 'NEW'),
       ('aaaaaaa4-aaaa-aaaa-aaaa-aaaaaaaaaaa4', 'bbbbbbb4-bbbb-bbbb-bbbb-bbbbbbbbbbb4',
        '44444444-4444-4444-4444-444444444444', 'GOOGL', 'SELL', 'LIMIT', 'DAY', 30, 150.00, 'NEW'),
       ('aaaaaaa5-aaaa-aaaa-aaaa-aaaaaaaaaaa5', 'bbbbbbb5-bbbb-bbbb-bbbb-bbbbbbbbbbb5',
        '44444444-4444-4444-4444-444444444444', 'AMZN', 'BUY', 'LIMIT', 'DAY', 25, 132.25, 'NEW');