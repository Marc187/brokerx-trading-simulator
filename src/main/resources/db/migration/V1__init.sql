CREATE TABLE accounts
(
    id              UUID PRIMARY KEY,
    email           TEXT                        NOT NULL UNIQUE,
    hashed_password TEXT                        NOT NULL,
    first_name      TEXT                        NOT NULL,
    last_name       TEXT                        NOt NULL,
    status          TEXT                        NOT NULL,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

CREATE INDEX idx_accounts_email ON accounts (email);

INSERT INTO accounts (id, email, hashed_password, first_name, last_name, status, created_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'alice@brokerx.test', '{bcrypt}$2a$10$abcdefghijklmnopqrstuvOnf0bT1h9iQ2', 'Alice', 'Trader', 'ACTIVE', NOW()),
       ('22222222-2222-2222-2222-222222222222', 'bob@brokerx.test', '{bcrypt}$2a$10$abcdefghijklmnopqrstuvOnf0bT1h9iQ2', 'Bob', 'Investor', 'PENDING', NOW()),
       ('33333333-3333-3333-3333-333333333333', 'carol@brokerx.test','{bcrypt}$2a$10$abcdefghijklmnopqrstuvOnf0bT1h9iQ2', 'Carol', 'Analyst', 'ACTIVE', NOW());
