-- The same durable row is a receipt for a fill and the user's notification.
CREATE TABLE execution_notifications (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    trade_id UUID NOT NULL,
    order_id UUID NOT NULL REFERENCES orders(id),
    account_id UUID NOT NULL,
    symbol VARCHAR(16) NOT NULL,
    side VARCHAR(8) NOT NULL,
    price NUMERIC(18, 2) NOT NULL CHECK (price > 0),
    quantity BIGINT NOT NULL CHECK (quantity > 0),
    remaining_quantity BIGINT NOT NULL CHECK (remaining_quantity >= 0),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (trade_id, side)
);
CREATE INDEX execution_feed ON execution_notifications(account_id, id);
