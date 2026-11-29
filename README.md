# CAZKA Card Service (`card-service`)

Layanan pengelolaan kartu RFID CAZKA (`cards`) dan ledger pembayaran atomik/idempotent (`wallet_transactions`) dalam integer Rupiah. Tidak menyediakan endpoint top-up maupun refund otomatis.

## 1. Endpoints

| API ID | Method | Path | Akses | Deskripsi |
|---|---|---|---|---|
| `API-CRD-01` | `GET` | `/api/v1/cards` | `OWNER`, `OPERATOR` | Daftar kartu terdaftar dengan pagination (`page`, `limit`) dan filter opsional `status`. |
| `API-CRD-02` | `POST` | `/api/v1/cards` | `OWNER`, `OPERATOR` | Registrasi kartu baru (`uidHash` SHA-256 64 hex, saldo awal `0`, status `ACTIVE`). |
| `INT-CRD-01` | `POST` | `/internal/v1/cards/verify-for-tapin` | Internal (`core-service`) | Validasi kartu untuk Tap In (terdaftar, `ACTIVE`, debounce, minimum balance). |
| `INT-CRD-02` | `POST` | `/internal/v1/cards/charge` | Internal (`core-service`) | Pemotongan saldo atomik & idempotent saat Tap Out + pencatatan `wallet_transactions`. |

> `API-CRD-03` (top-up) berstatus **DROPPED** dan tidak tersedia.

## 2. Konfigurasi & Spring Cloud Config

Konfigurasi dikelola melalui `infrastructure` (Spring Cloud Config Server):
- Shared profiles: `postgres`, `jwt`, `observability`
- Service-specific config: `infrastructure/config/card-service.yml`
- Port default: `8085` (`CAZKA_SERVER_PORT`)

## 3. Manual Database Migration

Card Service menggunakan PostgreSQL 18 database tunggal `cazka` dengan `spring.jpa.hibernate.ddl-auto: validate` (tanpa Flyway/Liquibase):
- Schema: `src/main/resources/db/manual/001__create_cards_and_wallet_transactions.sql`
- Template seed saldo demo: `src/main/resources/db/manual/002__seed_demo_card_balance_template.sql`
- Log eksekusi: `src/main/resources/db/manual/MANUAL_MIGRATION_LOG.md`

## 4. Build, Format & Test

```bash
./mvnw spotless:apply
./mvnw clean verify
```
