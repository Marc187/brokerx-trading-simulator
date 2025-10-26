CREATE TABLE trades
(
    id            UUID PRIMARY KEY, -- tradeId
    buy_order_id  UUID           NOT NULL,
    sell_order_id UUID           NOT NULL,
    symbol        VARCHAR(32)    NOT NULL,
    price         DECIMAL(18, 4) NOT NULL,
    quantity      BIGINT         NOT NULL,
    traded_at     TIMESTAMPTZ    NOT NULL,
    UNIQUE (id)
);

CREATE TABLE orders_working
(
    order_id           UUID PRIMARY KEY,
    client_order_id    UUID        NOT NULL,
    account_id         UUID        NOT NULL,
    symbol             VARCHAR(16) NOT NULL,
    side               VARCHAR(8)  NOT NULL,
    type               VARCHAR(8)  NOT NULL,
    tif                VARCHAR(8)  NOT NULL,
    initial_quantity   BIGINT      NOT NULL CHECK (initial_quantity > 0),
    remaining_quantity BIGINT      NOT NULL CHECK (remaining_quantity >= 0),
    limit_price        NUMERIC(18, 2),
    status             VARCHAR(32) NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK (
        (type = 'LIMIT' AND limit_price IS NOT NULL AND limit_price > 0)
            OR
        (type = 'MARKET' AND limit_price IS NULL)
        )
);