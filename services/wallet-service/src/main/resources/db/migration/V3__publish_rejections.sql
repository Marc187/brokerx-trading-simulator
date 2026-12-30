-- Published means the broker acknowledged the outcome, including refusals.
-- Unpublished V2 refusals become eligible for delivery on the next relay cycle.
ALTER TABLE settlement_outbox DROP CONSTRAINT settlement_outbox_check;

DROP INDEX pending_settlements;
CREATE INDEX pending_settlements ON settlement_outbox(sequence_id)
    WHERE published_at IS NULL;
