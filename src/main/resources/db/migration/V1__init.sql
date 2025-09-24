CREATE TABLE IF NOT EXISTS accounts
(
    id            VARCHAR(64) PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT accounts_status_chk CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED'))
);

-- Seed demo accounts
INSERT INTO accounts (id, email, password_hash, first_name, last_name, status, created_at)
VALUES ('acc_001', 'alice.active@demo.local', 'hash_active', 'Alice', 'Active', 'ACTIVE', NOW() - INTERVAL '5 days'),
       ('acc_002', 'paul.pending@demo.local', 'hash_pending', 'Paul', 'Pending', 'PENDING', NOW() - INTERVAL '1 day'),
       ('acc_003', 'rachel.rejected@demo.local', 'hash_rejected', 'Rachel', 'Rejected', 'REJECTED',
        NOW() - INTERVAL '2 days');