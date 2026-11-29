-- ============================================================================
-- Migration: 001__create_cards_and_wallet_transactions.sql
-- Service:   card-service
-- Database:  cazka (PostgreSQL 18)
-- Purpose:   Create Card-owned tables cards and wallet_transactions per CAZKA
--            ERD v0.4 with integer Rupiah BIGINT columns, non-negative checks,
--            unique uid_hash, unique idempotency_key, and ledger indexes.
--
-- Pre-checks (run manually before applying):
--   SELECT current_database(); -- expected: cazka
--   SELECT to_regclass('public.cards'), to_regclass('public.wallet_transactions');
-- ============================================================================

BEGIN;

CREATE TABLE IF NOT EXISTS cards (
    id          UUID                     PRIMARY KEY,
    uid_hash    VARCHAR(64)              NOT NULL,
    balance_rp  BIGINT                   NOT NULL DEFAULT 0,
    status      VARCHAR(20)              NOT NULL DEFAULT 'ACTIVE',
    last_tap_at TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_cards_uid_hash UNIQUE (uid_hash),
    CONSTRAINT ck_cards_balance_nonnegative CHECK (balance_rp >= 0),
    CONSTRAINT ck_cards_status CHECK (status IN ('ACTIVE', 'BLOCKED'))
);

CREATE TABLE IF NOT EXISTS wallet_transactions (
    id                UUID                     PRIMARY KEY,
    card_id           UUID                     NOT NULL,
    session_id        UUID                     NOT NULL,
    type              VARCHAR(20)              NOT NULL,
    amount_rp         BIGINT                   NOT NULL,
    balance_before_rp BIGINT                   NOT NULL,
    balance_after_rp  BIGINT                   NOT NULL,
    status            VARCHAR(40)              NOT NULL,
    idempotency_key   VARCHAR(100)             NOT NULL,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_wallet_transactions_card FOREIGN KEY (card_id) REFERENCES cards (id),
    CONSTRAINT uq_wallet_transactions_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT ck_wallet_transactions_type CHECK (type IN ('CHARGE_PAYMENT')),
    CONSTRAINT ck_wallet_transactions_status CHECK (status IN ('SUCCESS', 'FAILED_INSUFFICIENT_BALANCE')),
    CONSTRAINT ck_wallet_transactions_amount_nonnegative CHECK (amount_rp >= 0),
    CONSTRAINT ck_wallet_transactions_balances_nonnegative CHECK (
        balance_before_rp >= 0 AND balance_after_rp >= 0
    )
);

CREATE INDEX IF NOT EXISTS idx_wallet_transactions_card_created
    ON wallet_transactions (card_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_wallet_transactions_session_id
    ON wallet_transactions (session_id);

COMMIT;

-- ============================================================================
-- Post-check validation queries:
--   SELECT table_name FROM information_schema.tables
--    WHERE table_schema = 'public' AND table_name IN ('cards', 'wallet_transactions');
--   \d cards
--   \d wallet_transactions
--
-- Rollback / Recovery Note (only if no operational ledger data exists):
--   BEGIN;
--   DROP TABLE IF EXISTS wallet_transactions;
--   DROP TABLE IF EXISTS cards;
--   COMMIT;
-- ============================================================================
