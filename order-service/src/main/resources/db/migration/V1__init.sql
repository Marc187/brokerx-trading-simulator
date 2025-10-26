CREATE TABLE orders
(
    id                 UUID PRIMARY KEY,
    client_order_id    UUID        NOT NULL,
    account_id         UUID        NOT NULL,
    symbol             VARCHAR(16) NOT NULL,
    side               VARCHAR(8)  NOT NULL,
    type               VARCHAR(8)  NOT NULL,
    tif                VARCHAR(8)  NOT NULL,
    initial_quantity   BIGINT      NOT NULL CHECK (initial_quantity > 0),
    remaining_quantity BIGINT      NOT NULL CHECK (remaining_quantity >= 0),
    limit_price        NUMERIC(18, 2),
    status             VARCHAR(32)        NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (account_id, client_order_id),
    CHECK (
        (type = 'LIMIT' AND limit_price IS NOT NULL AND limit_price > 0)
            OR
        (type = 'MARKET' AND limit_price IS NULL)
        )
);

CREATE INDEX idx_orders_account ON orders (account_id, created_at DESC);
CREATE INDEX idx_orders_instrument ON orders (symbol, created_at DESC);

INSERT INTO orders (id, client_order_id, account_id, symbol, side, type, tif, initial_quantity, remaining_quantity,
                    limit_price,
                    status)
VALUES ('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1',
        '44444444-4444-4444-4444-444444444444', 'AAPL', 'BUY', 'LIMIT', 'DAY', 100, 100, 175.50, 'NEW'),
       ('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbb2',
        '44444444-4444-4444-4444-444444444444', 'TSLA', 'SELL', 'LIMIT', 'DAY', 50, 50, 245.00, 'NEW'),
       ('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaaa3', 'bbbbbbb3-bbbb-bbbb-bbbb-bbbbbbbbbbb3',
        '44444444-4444-4444-4444-444444444444', 'MSFT', 'BUY', 'MARKET', 'DAY', 20, 20, NULL, 'NEW'),
       ('aaaaaaa4-aaaa-aaaa-aaaa-aaaaaaaaaaa4', 'bbbbbbb4-bbbb-bbbb-bbbb-bbbbbbbbbbb4',
        '44444444-4444-4444-4444-444444444444', 'GOOGL', 'SELL', 'LIMIT', 'DAY', 30, 30, 150.00, 'NEW'),
       ('aaaaaaa5-aaaa-aaaa-aaaa-aaaaaaaaaaa5', 'bbbbbbb5-bbbb-bbbb-bbbb-bbbbbbbbbbb5',
        '44444444-4444-4444-4444-444444444444', 'AMZN', 'BUY', 'LIMIT', 'DAY', 25, 25, 132.25, 'NEW');