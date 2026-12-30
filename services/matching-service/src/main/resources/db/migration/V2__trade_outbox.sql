CREATE TABLE trade_outbox (
    seq BIGSERIAL PRIMARY KEY,
    trade_id UUID NOT NULL UNIQUE,
    payload TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);

CREATE INDEX trade_outbox_pending ON trade_outbox (seq) WHERE published_at IS NULL;
