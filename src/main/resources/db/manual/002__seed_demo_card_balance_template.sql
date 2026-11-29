-- ============================================================================
-- Template: 002__seed_demo_card_balance_template.sql
-- Service:  card-service
-- Database: cazka (PostgreSQL 18)
-- Purpose:  Manual demo balance seeding for registered prototype RFID cards.
--           CAZKA prototype does NOT provide top-up APIs; demo balance is
--           seeded directly in PostgreSQL by authorized personnel without
--           creating TOPUP rows in wallet_transactions.
-- ============================================================================

BEGIN;

UPDATE cards
   SET balance_rp = 50000,
       updated_at = NOW()
 WHERE uid_hash = '<64_CHAR_SHA256_HEX_UID_HASH>'
   AND status = 'ACTIVE';

COMMIT;

-- Post-check:
--   SELECT id, balance_rp, status, updated_at FROM cards WHERE uid_hash = '<64_CHAR_SHA256_HEX_UID_HASH>';
