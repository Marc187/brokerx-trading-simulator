ALTER TABLE execution_notifications
    ADD COLUMN outcome VARCHAR(8) NOT NULL DEFAULT 'SETTLED'
    CHECK (outcome IN ('SETTLED','REJECTED'));
