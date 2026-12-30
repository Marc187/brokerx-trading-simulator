-- The primary key also serves as the inbox for matched trade redeliveries.
CREATE TABLE settlement_outbox (
    sequence_id BIGSERIAL UNIQUE NOT NULL,
    trade_id UUID PRIMARY KEY,
    payload TEXT NOT NULL,
    rejection_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at TIMESTAMPTZ,
    CHECK (published_at IS NULL OR rejection_reason IS NULL)
);

CREATE INDEX pending_settlements ON settlement_outbox(sequence_id)
    WHERE published_at IS NULL AND rejection_reason IS NULL;
