---
document_id: CAZKA-IMPL-CRD-001
title: CAZKA Card Service Actual Implementation Specification
version: "1.0"
status: implemented_and_verified
language: id-ID
last_updated: 2026-11-29
parent_document:
  document_id: CAZKA-PRD-GEN-ENG-001
  version: "1.1"
source_prd:
  document_id: CAZKA-PRD-CRD-001
  version: "0.1"
reconciliation_log:
  document_id: CAZKA-REC-LOG-001
  path: ../CAZKA_Implementation_Decisions_and_Reconciliation_Log.md
service: Card Service
repository: card-service
port: 8085
runtime_environment: development
audience:
  - CAZKA project team
  - Backend developers
  - Core Service developers
  - Frontend developers
  - AI assistants and coding agents
---

# CAZKA — Card Service Actual Implementation Specification (v1.0)

> **Dokumen implementasi aktual (as-built).** Dokumen ini mengikuti struktur `CAZKA_Card_Service_PRD_v0.1.md`, mencerminkan implementasi kode, konfigurasi Config Server, manual SQL migration, kontrak public & internal API, atomic/idempotent charge, dan verifikasi test pada `card-service` dan `infrastructure`.

---

## 1. Kontrol Dokumen

| Atribut | Nilai |
|---|---|
| Nama dokumen | Card Service Actual Implementation Specification |
| Document ID | `CAZKA-IMPL-CRD-001` |
| Versi | `1.0` |
| Status dokumen | Implemented & Verified (`mvnw spotless:apply clean verify` BUILD SUCCESS) |
| Parent PRD | `CAZKA-PRD-GEN-ENG-001` v1.1 |
| Source Service PRD | `CAZKA-PRD-CRD-001` v0.1 |
| Reconciliation Log | `CAZKA_Implementation_Decisions_and_Reconciliation_Log.md` (`REC-CRD-01` .. `REC-CRD-06`) |
| Repository | `card-service` (+ `infrastructure/config/card-service.yml`) |
| Port default | `8085` (`CAZKA_SERVER_PORT`) |
| Runtime environment | `development` |

---

## 2. Ringkasan Service Aktual

`card-service` mengelola registrasi & daftar kartu RFID (`cards`), validasi Tap In (`INT-CRD-01`), serta pemotongan saldo atomik & idempotent pada Tap Out beserta ledger (`wallet_transactions`, `INT-CRD-02`).

- Seluruh nilai uang berupa **integer Rupiah (`BIGINT` / `long`)**, tanpa `float`/`double`.
- `API-CRD-03` (top-up), `TOPUP`, dan `REFUND` **tidak diimplementasikan** (berstatus DROPPED/OUT OF SCOPE).
- Kartu baru selalu dimulai dengan saldo `0` dan status `ACTIVE`; saldo demo diisi manual melalui template [002__seed_demo_card_balance_template.sql](src/main/resources/db/manual/002__seed_demo_card_balance_template.sql).

---

## 3. Kontrak API Aktual

### 3.1 Public API (`/api/v1/cards`, Role: `OWNER`, `OPERATOR`)
- **`GET /api/v1/cards?page=1&limit=10&status=ACTIVE`** (`API-CRD-01`):
  - `200 OK` (`SUCCESS`): daftar `{ id, uidHash, balance, status, lastTapAt }`.
  - `400` `ERR_INVALID_PAGINATION`, `401` `ERR_UNAUTHORIZED`.
- **`POST /api/v1/cards`** (`API-CRD-02`):
  - Request: `{ uidHash }` (64-char hex SHA-256; `initialBalance` dihapus per `REC-CRD-01`).
  - `201 Created` (`CARD_REGISTERED`): `{ id, uidHash, balance: 0, status: "ACTIVE", createdAt }`.
  - `400` `ERR_INVALID_UID_HASH`, `409` `ERR_CARD_ALREADY_EXISTS`.

### 3.2 Internal API (`/internal/v1/cards`, Caller: `core-service`)
- **`POST /internal/v1/cards/verify-for-tapin`** (`INT-CRD-01`):
  - Request: `{ cardUidHash, minBalanceRequired }`.
  - Memegang `PESSIMISTIC_WRITE` lock pada row kartu untuk mencegah race debounce.
  - Urutan validasi: `REJECTED_UNREGISTERED_CARD` -> `REJECTED_CARD_BLOCKED` -> `REJECTED_DEBOUNCE_TAP` (default 3 detik, configurable di `Infrastructure/config/card-service.yml`) -> `REJECTED_LOW_BALANCE` -> `isValid: true` (memperbarui `last_tap_at`).
- **`POST /internal/v1/cards/charge`** (`INT-CRD-02`):
  - Request: `{ cardId, sessionId, amount, idempotencyKey }`.
  - `200 OK`: `{ paymentSuccess: true, transactionId, balanceBefore, balanceAfter }` — update `cards.balance_rp` dan insert `wallet_transactions(SUCCESS)` dalam satu transaksi atomik dengan `PESSIMISTIC_WRITE` lock pada row kartu.
  - `422 Unprocessable Entity`:
    - Saldo tidak cukup -> `{ paymentSuccess: false, transactionId, balanceBefore, balanceAfter, requiredAmount, shortfallAmount, failureCode: "REJECTED_LOW_BALANCE", message }` (saldo tidak berubah, ledger `FAILED_INSUFFICIENT_BALANCE` tetap dicatat).
    - Kartu `BLOCKED` -> `{ paymentSuccess: false, failureCode: "REJECTED_CARD_BLOCKED", message }`.
  - `409 Conflict`:
    - Idempotent replay (key & payload sama) -> `{ paymentSuccess, isIdempotentReplay: true, transactionId, balanceBefore, balanceAfter, ... }` (tanpa debit kedua).
    - Key sama dengan payload berbeda -> `ERR_IDEMPOTENCY_CONFLICT` (`REC-CRD-04`).
  - `404 Not Found`: `ERR_CARD_NOT_FOUND`.

---

## 4. Data Model, Config Server & Security Aktual

- **Manual SQL Migration**: [001__create_cards_and_wallet_transactions.sql](src/main/resources/db/manual/001__create_cards_and_wallet_transactions.sql) (`cards` & `wallet_transactions`, `ddl-auto: validate`, tanpa Flyway/Liquibase).
- **Config Server**: `application.yml` me-load `postgres,jwt,observability` + [card-service.yml](../Infrastructure/config/card-service.yml) (`CAZKA_SERVER_PORT:8085`, `CAZKA_CARD_DEBOUNCE_SECONDS:3`, `DEFAULT_PAGE_SIZE:10`, `MAX_PAGE_SIZE:100`).
- **Logging & Privacy**: `logback-spring.xml` (Logback JSON + MDC allowlist). `uidHash` **tidak pernah ditulis ke log** dan seluruh DTO sensitif meredaksi `toString()`.

---

## 5. Hasil Verifikasi & Testing Aktual

Perintah: `./mvnw spotless:apply clean verify` (`-Dmaven.compiler.release=23` pada mesin lokal JDK 23).

| Test Suite | Cakupan | Hasil |
|---|---|---|
| `UidHashValidatorTest` (2 test) | Validasi 64-hex SHA-256, normalisasi lowercase, reject invalid/null | **PASS (2/2)** |
| `CardIntegrationTest` (3 test) | `API-CRD-01/02` (register, duplicate 409, invalid hash 400, list, invalid pagination 400), `INT-CRD-01` (unregistered, blocked, low balance, valid, debounce 3s), `INT-CRD-02` (atomic charge, idempotent replay 409, idempotency conflict 409, insufficient balance 422 + ledger), `X-Request-Id` | **PASS (3/3)** |
| `CardServiceApplicationTests` (1 test) | Context load | **PASS (1/1)** |
| `CardPostgresTestcontainersTest` (1 test) | `001__create_cards_and_wallet_transactions.sql` + `ddl-auto: validate` pada `postgres:18-alpine` | **SKIPPED** (Docker daemon tidak aktif di sesi lokal) |
| Spotless | Google Java Format AOSP | **PASS (clean)** |
