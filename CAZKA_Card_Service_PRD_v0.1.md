---
document_id: CAZKA-PRD-CRD-001
title: CAZKA Card Service Product Requirements Document
version: "0.1"
status: draft_for_review
language: id-ID
last_updated: 2026-11-22
parent_document:
  document_id: CAZKA-PRD-GEN-ENG-001
  version: "1.1"
  title: CAZKA General Product and Engineering Requirements Document
related_artifacts:
  - CAZKA_ERD_v0.4.dbml
  - CAZKA_Individual_Repository_PRD_Template_v0.8.md
repository: card-service
service: Card Service
port: 8085
audience:
  - CAZKA project team
  - Backend developers
  - Core Service developers
  - Frontend developers
  - QA/integration contributors
  - AI assistants and coding agents
---

# CAZKA — Card Service PRD

> Dokumen ini menetapkan requirement, batas tanggung jawab, kontrak, data ownership, perilaku transaksi, dan panduan implementasi untuk repository `card-service`. Dokumen ini merupakan turunan dari General & Engineering PRD v1.1 dan harus dibaca bersama API Schema, ERD v0.4, serta Enum Catalog.

## Instruksi untuk Kontributor dan AI

1. General & Engineering PRD v1.1 adalah baseline induk. Business rules yang telah disetujui tidak boleh diubah melalui PRD ini.
2. Card Service adalah pemilik logis tabel `cards` dan `wallet_transactions` dalam satu PostgreSQL database `cazka`. Kepemilikan logis tidak memberi service lain hak mengakses tabel tersebut secara langsung.
3. Pertahankan API ID, method, path, role, error code, dan response envelope yang ada. Perbedaan field lama dengan standar integer Rupiah wajib dicatat sebagai reconciliation.
4. `API-CRD-03` top-up adalah DROPPED dan tidak boleh dibuat atau diaktifkan kembali. `TOPUP` dan `REFUND` bukan tipe transaksi aktif pada prototype.
5. Saldo demo diinisialisasi melalui manual database insert sesuai keputusan proyek. Jangan menambahkan proses top-up atau mutasi saldo melalui dashboard/API.
6. Semantik field `initialBalance` pada `API-CRD-02` masih bertentangan dengan keputusan seed manual dan harus direkonsiliasi pada API Schema sebelum implementasi kontrak registration dinyatakan final.
7. INT-CRD-01 hanya memvalidasi kartu untuk Tap In; INT-CRD-02 melakukan debit pembayaran Tap Out secara atomik dan idempotent. Card Service tidak menyelesaikan charging session.
8. Seluruh nominal uang menggunakan integer Rupiah (`BIGINT` di database). Hindari `float` dan `double` untuk nilai uang.
9. Semua Java request/response DTO wajib berupa Java class biasa, bukan `record`. Jangan mengekspos JPA Entity sebagai response.
10. Konfigurasi menggunakan YAML dan Spring Cloud Config Client. Service tidak mengambil secret langsung dari AWS Secrets Manager dan tidak menggunakan secret injection terpisah.
11. Logging menggunakan Logback + SLF4J dengan structured JSON dan MDC. Jangan mencatat UID hash, raw card UID, credential, atau token.
12. Database migration dilakukan dengan manual SQL yang direview dan dieksekusi manual. Flyway, Liquibase, dan Hibernate auto-migration tidak digunakan.
13. Tandai kontrak atau perilaku yang belum diputuskan sebagai `PENDING`; jangan membuat endpoint, enum, tabel, atau business rule baru tanpa reconciliation dan approval.

## Status Keputusan

| Status | Makna |
|---|---|
| `DISETUJUI` | Ditentukan oleh General & Engineering PRD atau keputusan eksplisit pemilik proyek. |
| `PROPOSAL DISETUJUI` | Rekomendasi teknis yang telah disetujui sebagai standar engineering. |
| `PENDING` | Belum ada keputusan/kontrak final; implementasi yang bergantung padanya tidak boleh mengarang perilaku. |
| `NOT APPLICABLE` | Tidak relevan untuk Card Service; alasannya harus dicantumkan. |
| `OUT OF SCOPE` | Bukan tanggung jawab Card Service atau bukan fitur prototype. |

---

# 1. Kontrol Dokumen dan Riwayat Versi

| Atribut | Nilai |
|---|---|
| Nama dokumen | Card Service PRD |
| Document ID | `CAZKA-PRD-CRD-001` |
| Repository | `card-service` |
| Service | Card Service |
| Versi | `0.1` |
| Status | Draft untuk review |
| Parent document | General & Engineering PRD v1.1 |
| ERD baseline | CAZKA ERD v0.4 |
| Template baseline | Individual Repository PRD Template v0.8 |
| Port runtime lokal | `8085` |
| Runtime environment | `development` (satu-satunya runtime environment prototype) |
| Database | PostgreSQL 18, database tunggal `cazka` |
| Pemilik | Tim proyek CAZKA |
| Format | Markdown |

### 1.1 Riwayat Versi

| Versi | Tanggal | Perubahan | Status |
|---|---|---|---|
| 0.1 | 22 Nov 2026 | PRD individual pertama Card Service berdasarkan General & Engineering PRD v1.1, API Schema, ERD v0.4, dan Enum Catalog. | Draft untuk review |

---

# 2. Referensi dan Source Artifacts

| Artefak | Versi/ID | Bagian yang digunakan | Catatan konsistensi |
|---|---|---|---|
| General & Engineering PRD | v1.1 | Repository ownership, card functional requirements, payment/business rules, engineering conventions, database, security, logging, configuration, testing. | Parent baseline. |
| API Schema | `Teks yang ditempel (1).txt` | `API-CRD-01`, `API-CRD-02`, `INT-CRD-01`, `INT-CRD-02`; `API-CRD-03` ditinjau sebagai endpoint dropped. | Field uang pada contoh lama masih decimal; `initialBalance` pada API-CRD-02 belum selaras dengan manual DB seeding. |
| ERD | `CAZKA_ERD_v0.4.dbml` | Tabel `cards` dan `wallet_transactions`, indexes, dan physical/logical references. | Sumber struktur data Card Service. |
| Manual SQL Constraints | `CAZKA_ERD_v0.4_Manual_SQL_Constraints.sql` | Non-negative balance dan wallet transaction constraints. | Dijalankan melalui manual SQL, bukan startup migration. |
| Enum Catalog | `Markdown yang ditempel (1)(1).md` | `CardStatus`, `WalletTrxType`, `WalletTrxStatus`, serta rejection code Tap. | TOPUP/REFUND dan enum lama harus dianggap dropped sesuai General PRD. |
| Individual Repository PRD Template | v0.8 | Kedalaman struktur PRD, folder/class responsibility, data access, logging, security, config, testing. | Diikuti dan disesuaikan untuk Card Service. |
| Auth Service PRD | v0.8 | Standar autentikasi/authorization dashboard dan integrasi Request ID. | Card Service tidak memiliki user credentials atau token lifecycle. |
| Billing Service PRD | v0.1 | Consumer/provider boundary dan penggunaan minimum balance/billing result. | Billing menghitung amount; Card melakukan saldo check/debit. |

## 2.1 Urutan Repository

Repository `card-service` merupakan repository backend berikutnya setelah `billing-service` berdasarkan susunan repository resmi CAZKA. Port runtime lokal Card Service adalah `8085` sesuai General & Engineering PRD v1.1 Section 6.4.

---

# 3. Ringkasan Service

Card Service bertanggung jawab atas registrasi dan pembacaan kartu RFID, status kartu, pemeriksaan validitas kartu untuk Tap In, validasi debounce dan minimum balance, serta pemotongan saldo simulasi secara atomik ketika pelanggan melakukan Tap Out.

Card Service merupakan sumber kebenaran untuk data kartu dan saldo kartu. Satu database PostgreSQL `cazka` digunakan bersama service lain, tetapi hanya Card Service yang menjadi logical owner tabel `cards` dan `wallet_transactions`.

Card Service tidak menjadi payment gateway. Saldo merupakan saldo simulasi untuk prototype dan disediakan melalui proses seed database manual. Pelanggan tidak memiliki aplikasi mobile untuk melakukan top-up.

## 3.1 Tujuan Service

1. Menyimpan identitas kartu RFID dalam bentuk SHA-256 hash, bukan UID fisik mentah.
2. Menyediakan daftar kartu terdaftar, status, dan saldo kepada dashboard Owner/Operator.
3. Mendaftarkan kartu baru dengan UID hash yang valid dan mencegah pendaftaran duplikat.
4. Memvalidasi kartu berstatus `ACTIVE`, debounce tap, serta minimum balance pada Tap In.
5. Menolak kartu berstatus `BLOCKED` untuk transaksi Tap In/Tap Out.
6. Memotong saldo pada Tap Out secara atomik dan mencatat setiap charge attempt pada wallet ledger.
7. Menjaga saldo tidak pernah menjadi negatif.
8. Mencegah debit ganda melalui `idempotencyKey` dan transaksi database yang konsisten.
9. Menyediakan hasil pembayaran untuk Core Service agar proses session completion dapat diorkestrasi.

## 3.2 Non-goals

- Top-up saldo melalui dashboard atau API CAZKA.
- Integrasi payment gateway, e-wallet, bank, kartu debit/kredit, atau settlement sungguhan.
- Refund otomatis atau mutasi saldo korektif melalui aplikasi.
- Menentukan tarif atau menghitung base fee, energy cost, rental cost, dan total bill.
- Membuat, menyelesaikan, atau mengubah charging session.
- Menentukan apakah tap adalah `TAP_IN` atau `TAP_OUT`; keputusan tersebut dibuat Core berdasarkan konteks session/locker.
- Mengelola master station, locker, atau device.
- Menyimpan raw UID RFID atau private credential kartu.

---

# 4. Responsibilities, Scope, dan Boundary

## 4.1 In Scope

- Memiliki tabel `cards` dan `wallet_transactions`.
- Menyediakan `API-CRD-01` untuk daftar kartu.
- Menyediakan `API-CRD-02` untuk registrasi kartu, dengan reconciliation terkait `initialBalance`.
- Menyediakan `INT-CRD-01` untuk validasi kartu saat Tap In.
- Menyediakan `INT-CRD-02` untuk charge pembayaran saat Tap Out.
- Memvalidasi format `uidHash` sebagai string heksadesimal SHA-256 64 karakter.
- Memastikan `uid_hash` unik.
- Memvalidasi CardStatus `ACTIVE`/`BLOCKED`.
- Memeriksa debounce berdasarkan `last_tap_at`.
- Memeriksa minimum balance hanya pada Tap In.
- Menyimpan percobaan charge sukses maupun gagal karena insufficient balance.
- Menjaga mutasi saldo dan wallet ledger berada dalam satu transaksi database.
- Menerapkan idempotency untuk charge attempt.
- Menyediakan structured logging, metrics, tracing, error handling, security, dan automated tests sesuai standar CAZKA.

## 4.2 Out of Scope

| Area | Owner | Batas Card Service |
|---|---|---|
| Login, JWT, refresh, user master | Auth Service | Hanya menerima identitas/role yang sudah diverifikasi melalui jalur request resmi. |
| Routing public API | API Gateway | Card Service tetap menegakkan authorization pada endpoint domain. |
| Tap context dan orchestration | Core Service | Card tidak menentukan TAP_IN/TAP_OUT atau mengirim command ke ESP32. |
| Charging session, tap events, locker operational state | Session Service | Card hanya menerima `sessionId` sebagai logical reference saat charge. Tidak membaca tabel Session langsung. |
| Tarif dan total bill | Billing Service | Card menerima amount hasil kalkulasi; tidak menghitung ulang biaya. |
| RFID reader, ESP32, MQTT | `cazka-esp32`, Telemetry/Core | Card tidak membuka koneksi langsung ke AWS IoT Core. |
| Analytics | Analytics Service | Card menyediakan data saldo/ledger melalui kontrak resmi; tidak menyimpan agregasi analytics. |
| Saldo demo | Prosedur seed database manual | Tidak membuat transaksi TOPUP atau endpoint penambahan saldo. |

## 4.3 Data Ownership

| Database | Tabel | Logical owner | Isi |
|---|---|---|---|
| `cazka` | `cards` | Card Service | UID hash, saldo Rupiah, status kartu, waktu tap terakhir. |
| `cazka` | `wallet_transactions` | Card Service | Riwayat charge attempts, amount, saldo sebelum/sesudah, status, idempotency key, session reference. |

Ketentuan:

- Semua tabel berada dalam satu database PostgreSQL bernama `cazka`.
- `TableGroup card_service` pada ERD hanya menandai logical ownership, bukan database atau schema fisik terpisah.
- `wallet_transactions.card_id` adalah physical FK ke `cards.id`.
- `wallet_transactions.session_id` adalah logical UUID reference ke `session-service.charging_sessions.id`; tidak ada physical FK lintas-service.
- Card Service tidak boleh membaca/menulis `charging_sessions`, `tap_events`, `tariff_configs`, `users`, atau tabel service lain secara langsung.
- Nama database role dan GRANT spesifik Card Service masih `PENDING` mengikuti General & Engineering PRD. Prinsip least privilege tetap wajib.

## 4.4 Repository Interaction

| Consumer/provider | Arah | Kapabilitas | Contract | Catatan |
|---|---|---|---|---|
| `cazka-dashboard` melalui API Gateway | Dashboard → Card | List cards, register card. | `API-CRD-01`, `API-CRD-02`. | Akses OWNER dan OPERATOR sesuai API Schema. Tidak ada top-up. |
| Core Service | Core → Card | Verify card for Tap In. | `INT-CRD-01`. | Memeriksa hash, status, debounce, dan minimum balance. |
| Core Service | Core → Card | Charge card saat Tap Out. | `INT-CRD-02`. | Card melakukan debit atomik dan menyimpan ledger. |
| Billing Service | Billing → Core → Card | Sumber nilai minimum balance dan hasil perhitungan tagihan. | Billing tariff contract dan `INT-CRD-01`/`INT-CRD-02`. | Card tidak memanggil Billing langsung kecuali kontrak baru disepakati. Nilai minimum/charge amount dikirim oleh Core. |
| Session Service | Core ↔ Session; Card menyimpan session ID | Referensi transaksi pembayaran ke sesi. | `INT-CRD-02.sessionId`; ERD logical reference. | Card tidak query Session database. |
| Auth Service / API Gateway | Gateway → Card | Identitas dan role dashboard. | Bearer access token dan access matrix. | Validasi role tetap harus berlaku pada Card Service. |

---

# 5. Actors, Roles, dan Permissions

| Aktor | Hak terhadap Card Service | Batasan |
|---|---|---|
| OWNER | Melihat daftar kartu dan mendaftarkan kartu. | Tidak melakukan top-up atau refund melalui CAZKA. |
| OPERATOR | Melihat daftar kartu dan mendaftarkan kartu. | Tidak melakukan top-up atau refund melalui CAZKA. |
| Core Service identity | Memanggil verify-for-tapin dan charge. | Hanya operasi internal sesuai kontrak. Tidak boleh mengubah status kartu atau membuat saldo baru secara bebas. |
| API Gateway | Meneruskan request dashboard dan Request ID. | Tidak menggantikan authorization check Card Service. |
| ESP32 | Tidak memanggil Card Service secara langsung. | Mengirim RFID tap ke MQTT/Core; Card Service diakses melalui Core. |

Authorization wajib ditegakkan di backend. Menyembunyikan menu dashboard bukan mekanisme keamanan.

---

# 6. Functional Requirements

| ID | Nama | Requirement | Acceptance criteria minimum |
|---|---|---|---|
| FR-CRD-01 | Card listing | Dashboard dapat melihat daftar kartu terdaftar, status, saldo, dan waktu tap terakhir. | `API-CRD-01` mengembalikan data sesuai filter/pagination dan role OWNER/OPERATOR. |
| FR-CRD-02 | Card registration | Dashboard dapat mendaftarkan kartu RFID baru. | `API-CRD-02` menolak hash tidak valid dan UID hash yang sudah terdaftar. Penanganan `initialBalance` harus diselesaikan melalui reconciliation API Schema. |
| FR-CRD-03 | Card status validation | Sistem mendukung status `ACTIVE` dan `BLOCKED`. | Kartu `BLOCKED` ditolak pada Tap In dan Tap Out. Mekanisme perubahan status dan audit perubahan masih PENDING. |
| FR-CRD-04 | Tap In validation | Card Service memvalidasi kartu, status, debounce, dan minimum balance pada Tap In. | `INT-CRD-01` mengembalikan `isValid` dan rejection code yang sesuai. Pemeriksaan minimum balance tidak dilakukan pada Tap Out. |
| FR-CRD-05 | Atomic charge | Card Service memotong saldo ketika Tap Out dan menyimpan wallet transaction secara atomik. | Jika berhasil, saldo berkurang sebesar amount dan ledger `SUCCESS` tercatat. Jika saldo kurang, saldo tidak berubah dan ledger `FAILED_INSUFFICIENT_BALANCE` tercatat. |
| FR-CRD-06 | Idempotent charge | Charge request dilindungi oleh idempotency key. | Pengulangan request dengan key yang sama tidak menyebabkan debit ganda dan mengembalikan hasil attempt tersimpan. |
| FR-CRD-07 | Non-negative balance | Saldo kartu tidak boleh kurang dari nol. | Constraint database dan transaksi aplikasi menolak mutasi yang membuat saldo negatif. |
| FR-CRD-08 | Wallet ledger traceability | Setiap charge attempt tercatat dengan session reference, amount, before/after balance, status, key, dan timestamp. | Dapat ditelusuri untuk transaksi sukses maupun gagal insufficient balance. |

## 6.1 Functional Requirements yang Tidak Aktif

| Item | Status | Ketentuan |
|---|---|---|
| `API-CRD-03` POST `/api/v1/cards/{cardId}/topup` | DROPPED | Jangan dibuat, ditampilkan, atau dipanggil. |
| `WalletTrxType.TOPUP` | DROPPED | Bukan transaksi aktif. |
| `WalletTrxType.REFUND` | OUT OF SCOPE | Refund otomatis tidak disediakan dalam prototype. |
| Payment gateway/e-wallet integration | OUT OF SCOPE | Saldo simulasi; tidak ada integrasi pembayaran nyata. |
| Card mobile/customer app | OUT OF SCOPE | Pelanggan hanya menggunakan kartu RFID dan display loker. |

---

# 7. API dan Internal Contract

## 7.1 Public API

Semua public API diakses melalui API Gateway. Response envelope tetap mengikuti standar General & Engineering PRD dan API Schema.

### API-CRD-01 — List Cards

| Atribut | Nilai |
|---|---|
| API ID | `API-CRD-01` |
| Method | `GET` |
| Path | `/api/v1/cards` |
| Service | Card Service |
| Access | `OWNER`, `OPERATOR` |
| Requirement | FR-CRD-01 |
| Fungsi | Mengambil daftar kartu terdaftar, status, dan saldo. |

Query pada API Schema:

| Parameter | Contoh | Ketentuan |
|---|---|---|
| `page` | `1` | Pagination FE-driven; minimal 1. |
| `limit` | `10` | Validasi nilai pagination dasar. |
| `status` | `ACTIVE` | Filter opsional berdasarkan CardStatus. |

Struktur data response sesuai API Schema saat ini memuat `id`, `uidHash`, `balance`, `status`, dan `lastTapAt`. Field uang `balance` wajib bernilai integer Rupiah sesuai General & Engineering PRD, bukan decimal. Nama JSON dipertahankan sampai API Schema direvisi.

Error yang sudah tercantum:

| HTTP | Error code | Kondisi |
|---:|---|---|
| 400 | `ERR_INVALID_PAGINATION` | `page` atau parameter pagination tidak valid. |
| 401 | `ERR_UNAUTHORIZED` | Access token tidak valid/tidak ada, sesuai envelope API umum. |
| 403 | Error role sesuai API/security standard | Role tidak berhak mengakses endpoint. Kode spesifik perlu mengikuti API Schema yang berlaku. |

### API-CRD-02 — Register Card

| Atribut | Nilai |
|---|---|
| API ID | `API-CRD-02` |
| Method | `POST` |
| Path | `/api/v1/cards` |
| Service | Card Service |
| Access | `OWNER`, `OPERATOR` |
| Requirement | FR-CRD-02 |
| Fungsi | Mendaftarkan kartu RFID baru. |

Kontrak yang tercantum saat ini:

```json
{
  "uidHash": "f6a622d446d02109b88d823b5e7331999117d63386796370f74a3822146c31c4",
  "initialBalance": 50000
}
```

Response contoh saat ini memuat `id`, `uidHash`, `balance`, `status`, dan `createdAt`, dengan success code `CARD_REGISTERED`.

Error yang sudah tercantum:

| HTTP | Error code | Kondisi |
|---:|---|---|
| 400 | `ERR_INVALID_UID_HASH` | `uidHash` bukan string hexadecimal SHA-256 64 karakter. |
| 409 | `ERR_CARD_ALREADY_EXISTS` | UID hash sudah terdaftar. |
| 401 | `ERR_UNAUTHORIZED` | Access token tidak valid/tidak ada. |
| 403 | Error role sesuai API/security standard | Role tidak berhak mengakses endpoint. |

**PENDING — `initialBalance` reconciliation:** API Schema lama menyertakan `initialBalance`, tetapi keputusan prototype terbaru menetapkan saldo demo dibuat melalui manual database insert dan tidak ada top-up melalui aplikasi. Oleh sebab itu, `initialBalance` tidak boleh digunakan untuk membuka jalur mutasi saldo dari dashboard. API Schema harus diperbarui untuk menghapus field tersebut atau menetapkan alur seed terpisah yang secara eksplisit disetujui. Sampai perubahan kontrak disetujui, semantik `initialBalance` belum final dan implementasi registration tidak boleh mengarang perilakunya. ERD `cards.balance_rp` memiliki default `0`; saldo demo disiapkan melalui manual SQL seed yang diawasi.

## 7.2 Internal API

Internal API dipanggil oleh Core Service. Method, path, request/response yang tertulis di bawah mengikuti API Schema saat ini. Field uang mengikuti standar integer Rupiah; contoh decimal lama perlu direkonsiliasi.

### INT-CRD-01 — Verify Card for Tap In

| Atribut | Nilai |
|---|---|
| API ID | `INT-CRD-01` |
| Method | `POST` |
| Path | `/internal/v1/cards/verify-for-tapin` |
| Caller | Core Service |
| Requirement | FR-CRD-03, FR-CRD-04 |
| Fungsi | Memvalidasi status kartu, debounce tap, dan kecukupan minimum balance saat Tap In. |

Request contoh sesuai kontrak:

```json
{
  "cardUidHash": "f6a622d446d02109b88d823b5e7331999117d63386796370f74a3822146c31c4",
  "minBalanceRequired": 15000
}
```

Response valid:

```json
{
  "isValid": true,
  "cardId": "<uuid-card>",
  "currentBalance": 50000,
  "rejectionCode": null
}
```

Response tidak valid wajib membawa rejection code dan message yang aman untuk diteruskan Core/display. Rejection yang sudah ada di katalog:

| Rejection code | Kondisi |
|---|---|
| `REJECTED_UNREGISTERED_CARD` | Hash kartu tidak ditemukan. |
| `REJECTED_CARD_BLOCKED` | Kartu terdaftar tetapi status `BLOCKED`. |
| `REJECTED_LOW_BALANCE` | Saldo di bawah `minBalanceRequired`. |
| `REJECTED_DEBOUNCE_TAP` | Tap terlalu cepat setelah tap sebelumnya. |

API Schema memberi contoh pesan debounce “harap tunggu 3 detik”. Angka 3 detik diperlakukan sebagai nilai yang tercantum dalam contoh kontrak, tetapi apakah angka tersebut fixed atau configurable masih `PENDING`.

Aturan:
- Status harus `ACTIVE`.
- Minimum balance diperiksa pada Tap In saja; Card Service tidak perlu memeriksa kecukupan minimum balance pada Tap Out.
- `minBalanceRequired` berasal dari tarif aktif yang diperoleh Core/Billing, bukan konstanta yang ditetapkan Card Service.
- Card Service tidak membuat charging session dan tidak memutuskan apakah locker tersedia.
- `last_tap_at` digunakan untuk mendukung debounce. Detail apakah timestamp diperbarui untuk setiap registered-card attempt atau hanya attempt tertentu perlu ditetapkan secara konsisten dalam implementasi; lihat PENDING.

### INT-CRD-02 — Charge Card

| Atribut | Nilai |
|---|---|
| API ID | `INT-CRD-02` |
| Method | `POST` |
| Path | `/internal/v1/cards/charge` |
| Caller | Core Service |
| Requirement | FR-CRD-05, FR-CRD-06, FR-CRD-08 |
| Fungsi | Memotong saldo secara atomik saat Tap Out dan mencatat wallet transaction. |

Request contoh sesuai kontrak:

```json
{
  "cardId": "<uuid-card>",
  "sessionId": "<uuid-session>",
  "amount": 8500,
  "idempotencyKey": "dev01_card_1760714110"
}
```

`amount` adalah total tagihan final yang diberikan Core setelah Billing menghitung base fee, rental cost, dan energy cost. Card Service tidak mengkalkulasi ulang komponen biaya.

Response sukses:

```json
{
  "paymentSuccess": true,
  "transactionId": "<uuid-wallet-transaction>",
  "balanceBefore": 50000,
  "balanceAfter": 41500,
  "failureCode": null
}
```

Response insufficient balance:

```json
{
  "paymentSuccess": false,
  "transactionId": "<uuid-wallet-transaction>",
  "balanceBefore": 5000,
  "balanceAfter": 5000,
  "requiredAmount": 8500,
  "shortfallAmount": 3500,
  "failureCode": "REJECTED_LOW_BALANCE",
  "message": "Saldo tidak mencukupi untuk menyelesaikan pembayaran."
}
```

Response duplicate/replay sesuai contoh API Schema:

```json
{
  "paymentSuccess": true,
  "isIdempotentReplay": true,
  "transactionId": "<uuid-original-transaction>",
  "balanceBefore": 50000,
  "balanceAfter": 41500,
  "message": "Transaksi sudah pernah diproses sebelumnya, mengembalikan hasil sebelumnya."
}
```

Catatan:
- Contoh angka di atas hanya ilustrasi. Semua nilai Rupiah pada kontrak aktual harus berupa integer.
- API Schema lama memberi HTTP 422 untuk insufficient balance dan HTTP 409 untuk idempotent replay. Perilaku response harus mengikuti kontrak setelah nilai uang diselaraskan.
- Request yang sama dengan `idempotencyKey` yang sama tidak boleh menyebabkan debit kedua.
- Jika Tap Out diulang setelah pelanggan memperoleh saldo melalui proses di luar CAZKA, attempt pembayaran baru harus dapat dibedakan dari attempt gagal sebelumnya. Penggunaan key baru untuk attempt bisnis baru direkomendasikan; definisi pembentukan key berada pada Core/MQTT/API flow dan harus konsisten dengan kontrak idempotency.

## 7.3 Endpoint yang Tidak Boleh Diimplementasikan

| ID | Method/path | Status | Alasan |
|---|---|---|---|
| `API-CRD-03` | `POST /api/v1/cards/{cardId}/topup` | DROPPED | CAZKA tidak menyediakan fitur top-up. Saldo demo disiapkan dengan manual DB insert. |

---

# 8. Business Rules

| ID | Rule | Ketentuan |
|---|---|---|
| CRD-BR-001 | Card identity | Identitas kartu disimpan sebagai SHA-256 hash UID sepanjang 64 karakter hexadecimal; UID fisik mentah tidak disimpan. |
| CRD-BR-002 | Unique card | Satu `uid_hash` hanya boleh terdaftar satu kali. |
| CRD-BR-003 | Active card | Hanya kartu berstatus `ACTIVE` yang dapat digunakan untuk Tap In/Tap Out. |
| CRD-BR-004 | Blocked card | Kartu `BLOCKED` ditolak saat Tap In/Tap Out. |
| CRD-BR-005 | Minimum balance | Minimum balance dicek hanya pada Tap In. |
| CRD-BR-006 | No Tap In debit | Tidak ada pemotongan saldo pada Tap In. |
| CRD-BR-007 | Tap Out debit | Saldo dipotong hanya saat Tap Out, setelah total bill final tersedia. |
| CRD-BR-008 | Insufficient balance | Jika saldo kurang dari total bill, wallet transaction dicatat `FAILED_INSUFFICIENT_BALANCE`, saldo tetap sama, dan Core tidak boleh menyelesaikan Tap Out atau membuka locker. |
| CRD-BR-009 | Atomicity | Update saldo dan pencatatan wallet transaction sukses harus berada dalam satu transaksi database. |
| CRD-BR-010 | Idempotency | Satu idempotency key hanya memproses satu payment attempt; replay tidak boleh membuat debit baru. |
| CRD-BR-011 | Integer Rupiah | Saldo dan amount disimpan/ditransmisikan sebagai integer Rupiah; tidak menggunakan pecahan Rupiah. |
| CRD-BR-012 | One database | Tabel Card berada di database tunggal `cazka`, tetapi hanya Card Service menjadi logical owner. |
| CRD-BR-013 | No top-up | TOPUP tidak aktif. Saldo awal demo dibuat secara manual di database. |
| CRD-BR-014 | No automatic refund | REFUND dan automatic refund bukan fitur prototype. |
| CRD-BR-015 | Card not session owner | Kepemilikan session divalidasi Core/Session. Card Service menerima `cardId` dan `sessionId` dari Core; tidak membaca Session table langsung. |

## 8.1 Debounce

- `cards.last_tap_at` digunakan sebagai data pendukung debounce.
- API Schema memberi contoh penolakan ketika tap berulang terlalu cepat dan menampilkan instruksi menunggu 3 detik.
- Nilai 3 detik dapat dipakai sebagai baseline perilaku contoh untuk pengujian, tetapi sumber nilai final (configuration vs fixed business constant), aturan update `last_tap_at`, dan apakah attempt yang ditolak ikut memperbarui timestamp masih `PENDING`.
- Validasi dan update waktu tap harus aman terhadap request paralel agar dua tap hampir bersamaan tidak sama-sama dinyatakan valid.

## 8.2 Insufficient Balance dan Retry

- Pada insufficient balance, Card Service menyimpan wallet transaction dengan status `FAILED_INSUFFICIENT_BALANCE`.
- `balance_after_rp` harus sama dengan `balance_before_rp`; saldo `cards.balance_rp` tidak berubah.
- Tap event `REJECTED_LOW_BALANCE` dicatat oleh Session/Core flow sesuai ownership event, bukan ditulis Card Service ke tabel `tap_events`.
- Setelah pengguna memperoleh saldo melalui proses di luar CAZKA, pengguna dapat mencoba Tap Out lagi. Percobaan charge baru perlu idempotency key baru; retry teknis dari request yang sama tetap menggunakan key yang sama.
- Detail pembuatan idempotency key pada Core dan penanganan retry setelah failed attempt harus selaras dengan General/API/MQTT contract.

## 8.3 Balance Seeding

- Tidak ada fitur dashboard/API untuk top-up atau initial balance mutation.
- Untuk demo, saldo awal kartu dibuat melalui manual SQL insert/update yang direview dan dicatat.
- Operasi seed harus menjaga `balance_rp >= 0`.
- Seed saldo bukan `wallet_transactions.TOPUP`, sebab TOPUP tidak aktif dalam prototype.
- Akses database untuk seed hanya oleh personel berwenang dan tidak boleh menjadi jalur aplikasi runtime.

---

# 9. Data Model dan Persistence

## 9.1 Table Ownership

| Database | Table | Ownership | Purpose |
|---|---|---|---|
| `cazka` | `cards` | Card Service | Identitas kartu, saldo, status, last tap. |
| `cazka` | `wallet_transactions` | Card Service | Ledger charge attempts Tap Out. |

## 9.2 Tabel `cards`

Sesuai ERD v0.4:

| Field | Type | Constraint/default | Makna |
|---|---|---|---|
| `id` | `uuid` | PK | ID kartu internal. |
| `uid_hash` | `varchar(64)` | UNIQUE, NOT NULL | SHA-256 hash UID RFID. |
| `balance_rp` | `bigint` | NOT NULL, default `0` | Saldo integer Rupiah. |
| `status` | `varchar(20)` | NOT NULL, default `ACTIVE` | `ACTIVE` atau `BLOCKED`. |
| `last_tap_at` | `timestamptz` | nullable | Waktu tap terakhir untuk debounce. |
| `created_at` | `timestamptz` | NOT NULL, default `now()` | Waktu registrasi. |
| `updated_at` | `timestamptz` | nullable | Waktu update terakhir. |

## 9.3 Tabel `wallet_transactions`

Sesuai ERD v0.4:

| Field | Type | Constraint/default | Makna |
|---|---|---|---|
| `id` | `uuid` | PK | ID transaksi wallet. |
| `card_id` | `uuid` | NOT NULL, FK ke `cards.id` | Kartu yang dikenakan charge. |
| `session_id` | `uuid` | NOT NULL, logical reference | ID charging session dari Session Service. |
| `type` | `varchar(20)` | NOT NULL | Nilai aktif hanya `CHARGE_PAYMENT`. |
| `amount_rp` | `bigint` | NOT NULL | Nominal Rupiah yang dicoba dipotong. |
| `balance_before_rp` | `bigint` | NOT NULL | Saldo sebelum attempt. |
| `balance_after_rp` | `bigint` | NOT NULL | Saldo setelah attempt; sama dengan before jika insufficient. |
| `status` | `varchar(40)` | NOT NULL | `SUCCESS` atau `FAILED_INSUFFICIENT_BALANCE`. |
| `idempotency_key` | `varchar(100)` | UNIQUE, NOT NULL | Identifier pencegah pemrosesan ganda. |
| `created_at` | `timestamptz` | NOT NULL, default `now()` | Waktu pencatatan attempt. |

## 9.4 Index dan Constraints

Indeks pada ERD v0.4:

- `wallet_transactions(card_id, created_at)` untuk riwayat transaksi kartu.
- `wallet_transactions(session_id)` untuk trace transaksi terhadap session ID.
- Unique index pada `cards.uid_hash`.
- Unique index pada `wallet_transactions.idempotency_key`.

Manual SQL constraints dari ERD:

```sql
ALTER TABLE cards
    ADD CONSTRAINT ck_cards_balance_nonnegative
    CHECK (balance_rp >= 0);

ALTER TABLE wallet_transactions
    ADD CONSTRAINT ck_wallet_transactions_amount_nonnegative
    CHECK (amount_rp >= 0);

ALTER TABLE wallet_transactions
    ADD CONSTRAINT ck_wallet_transactions_balances_nonnegative
    CHECK (balance_before_rp >= 0 AND balance_after_rp >= 0);
```

Constraint tambahan `UNIQUE` untuk satu payment `SUCCESS` per `session_id` dapat memperkuat perlindungan terhadap dua idempotency key yang berbeda untuk session yang sama. Constraint tersebut **belum ada dalam ERD v0.4** dan berstatus `PENDING` untuk review ERD; jangan menambahkannya diam-diam.

## 9.5 Data Retention dan Sensitive Data

- Jangan simpan raw RFID UID.
- `uid_hash` tetap diperlakukan sebagai identifier sensitif; jangan ditulis utuh dalam application log.
- Jangan menyimpan password, token, AWS credential, atau private key pada Card Service.
- Wallet ledger harus tetap tersedia untuk traceability transaksi sesuai retention policy yang akan ditentukan di tingkat proyek. Retention period numerik masih `PENDING`.

---

# 10. Business Flow

## 10.1 Card Registration

1. Owner/Operator mengirim request registrasi melalui dashboard dan API Gateway.
2. Card Service memvalidasi access role dan format `uidHash` 64 karakter hexadecimal.
3. Card Service memeriksa apakah `uid_hash` sudah ada.
4. Jika sudah terdaftar, endpoint mengembalikan `ERR_CARD_ALREADY_EXISTS`.
5. Jika valid dan belum ada, Card Service menyimpan kartu dengan ID baru dan status `ACTIVE`.
6. Saldo awal mengikuti keputusan seed manual. Karena API Schema lama menyertakan `initialBalance`, detail request/response harus diselaraskan sebelum kontrak registration final.
7. Service mengembalikan response sesuai API Schema yang sudah direkonsiliasi.

## 10.2 Tap In Validation — INT-CRD-01

1. ESP32 mengirim tap event ke Core melalui MQTT-01.
2. Core menentukan konteks tap sebagai TAP_IN berdasarkan kondisi locker/session.
3. Core mendapatkan minimum balance dari tarif aktif melalui Billing.
4. Core memanggil INT-CRD-01 dengan `cardUidHash` dan `minBalanceRequired`.
5. Card Service mencari kartu berdasarkan `uid_hash`.
6. Jika tidak ditemukan, Card Service mengembalikan `REJECTED_UNREGISTERED_CARD`.
7. Jika status `BLOCKED`, Card Service mengembalikan `REJECTED_CARD_BLOCKED`.
8. Jika masih dalam debounce interval, Card Service mengembalikan `REJECTED_DEBOUNCE_TAP`.
9. Jika balance di bawah minimum, Card Service mengembalikan `REJECTED_LOW_BALANCE`.
10. Jika semua validasi lulus, Card Service mengembalikan `isValid: true`, `cardId`, dan current balance. Core melanjutkan orchestration ke Session Service.
11. Card Service tidak membuat session dan tidak mengirim command ke ESP32.

## 10.3 Tap Out Charge — INT-CRD-02

1. Core mengidentifikasi tap sebagai TAP_OUT dan memastikan cardId adalah pemilik session melalui alur Session/Core.
2. Billing menghasilkan total bill final.
3. Core memanggil INT-CRD-02 dengan `cardId`, `sessionId`, `amount`, dan `idempotencyKey`.
4. Card Service memeriksa apakah idempotency key sudah pernah diproses.
5. Untuk request baru, Card Service memastikan kartu dapat dikenakan charge dan mengunci/mengamankan row saldo agar concurrent debit tidak menyebabkan race condition.
6. Jika saldo mencukupi, Card Service mengurangi balance dan membuat wallet transaction `CHARGE_PAYMENT` dengan status `SUCCESS` dalam satu transaksi database.
7. Jika saldo tidak mencukupi, Card Service tidak mengubah saldo tetapi tetap membuat wallet transaction `FAILED_INSUFFICIENT_BALANCE` dengan balance before/after sama.
8. Card Service mengembalikan transaction result ke Core.
9. Core hanya melanjutkan penyelesaian sesi dan membuka locker setelah payment success.
10. Jika payment gagal karena insufficient balance, session tetap ACTIVE, locker tetap terkunci, dan pengguna perlu memperoleh saldo melalui proses eksternal lalu mengulangi Tap Out.

## 10.4 Duplicate/Retry Charge

- Retry transport untuk request yang sama harus mengirim idempotency key yang sama.
- Jika key telah tercatat, Card Service mengembalikan hasil attempt tersimpan dan tidak mengubah saldo lagi.
- Payment attempt baru setelah insufficient balance bukan retry teknis terhadap request yang sama; attempt bisnis baru harus memakai key baru.
- Perilaku ketika key sama dikirim dengan payload berbeda perlu ditetapkan secara eksplisit; rekomendasi adalah menolak sebagai idempotency conflict dan mencatat warning tanpa mutasi saldo. Status keputusan `PENDING`.

---

# 11. Architecture dan Dependencies

## 11.1 Architecture Style

Card Service memakai Lightweight Hexagonal Architecture dengan package-by-feature dan layer. Domain card dan payment tidak boleh bergantung pada Spring MVC, JPA, AWS SDK, atau API Gateway.

```text
Public/Internal HTTP Adapter
          |
          v
Controller + Request DTO classes
          |
          v
Application Use Cases
          |
          +------------------------------+
          |                              |
          v                              v
Card Domain                      Wallet/Payment Domain
          |                              |
          v                              v
Card Repository Port       WalletTransaction Repository Port
          |                              |
          v                              v
JPA Persistence Adapters (owned tables only)
          |
          v
Single PostgreSQL database: cazka
          |
          +-- cards
          +-- wallet_transactions
```

## 11.2 Dependencies

| Dependency | Penggunaan | Status |
|---|---|---|
| Java 25 | Backend language | DISETUJUI |
| Spring Boot 4.1.1 | Application framework | DISETUJUI |
| Maven | Build tool | DISETUJUI |
| Spring Web | Public/internal REST controllers | Engineering baseline |
| Spring Security | Authentication/authorization integration | Mengikuti General & Engineering PRD dan konfigurasi service security. |
| Spring Data JPA + Hibernate | Persistence tabel Card | PROPOSAL DISETUJUI |
| PostgreSQL 18 | Database tunggal `cazka` | DISETUJUI |
| Spring Cloud Config Client | Mengambil YAML dan resolved secret properties | DISETUJUI |
| Logback + SLF4J | Structured application logging | DISETUJUI |
| Micrometer + OpenTelemetry | Metrics dan distributed tracing | DISETUJUI |
| CloudWatch Agent / CloudWatch / X-Ray | AWS observability backend | DISETUJUI |
| AWS IoT SDK/MQTT client | Tidak digunakan langsung | NOT APPLICABLE; Core/Telemetry mengelola jalur MQTT. |
| Payment gateway SDK | Tidak digunakan | OUT OF SCOPE. |

---

# 12. Struktur Package dan Folder

Struktur berikut adalah target awal yang wajib digunakan/diadaptasi tanpa mengubah feature boundary. Package root mengikuti Group ID `com.cazka` dan nama aplikasi `card`.

```text
card-service/
├── src/
│   ├── main/
│   │   ├── java/com/cazka/card/
│   │   │   ├── CardServiceApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── PersistenceConfig.java
│   │   │   │   └── ObservabilityConfig.java
│   │   │   ├── common/
│   │   │   │   ├── exception/
│   │   │   │   ├── response/
│   │   │   │   └── validation/
│   │   │   ├── card/
│   │   │   │   ├── api/
│   │   │   │   │   ├── CardController.java
│   │   │   │   │   ├── dto/
│   │   │   │   │   └── mapper/
│   │   │   │   ├── application/
│   │   │   │   │   ├── ListCardsUseCase.java
│   │   │   │   │   ├── RegisterCardUseCase.java
│   │   │   │   │   └── VerifyCardForTapInUseCase.java
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   ├── port/
│   │   │   │   │   └── policy/
│   │   │   │   └── infrastructure/
│   │   │   │       └── persistence/
│   │   │   └── payment/
│   │   │       ├── api/
│   │   │       │   ├── InternalCardController.java
│   │   │       │   ├── dto/
│   │   │       │   └── mapper/
│   │   │       ├── application/
│   │   │       │   └── ChargeCardUseCase.java
│   │   │       ├── domain/
│   │   │       │   ├── model/
│   │   │       │   ├── port/
│   │   │       │   └── policy/
│   │   │       └── infrastructure/
│   │   │           └── persistence/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/manual/
│   └── test/
│       └── java/com/cazka/card/
│           ├── card/
│           │   ├── application/
│           │   ├── domain/
│           │   └── infrastructure/
│           └── payment/
│               ├── application/
│               ├── domain/
│               └── infrastructure/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 12.1 Definisi Folder

| Folder | Tanggung jawab |
|---|---|
| `config` | Security, JPA, dan observability configuration; tidak menyimpan secret. |
| `common` | Exception, response helper, dan validation lintas feature Card Service saja. |
| `card/api` | Controller dan request/response DTO untuk API-CRD-01/02. |
| `card/application` | Use case list, register, dan verify-for-tapin. |
| `card/domain` | Card model, CardStatus, hash value validation, repository ports, dan business policy. |
| `card/infrastructure/persistence` | JPA entity, Spring Data repository, dan adapter untuk tabel `cards`. |
| `payment/api` | Internal controller dan DTO untuk INT-CRD-02. |
| `payment/application` | Use case charge dan pengaturan transaction boundary. |
| `payment/domain` | WalletTransaction model, WalletTrxType/Status, idempotency policy, dan repository ports. |
| `payment/infrastructure/persistence` | Adapter JPA untuk `wallet_transactions` dan query saldo kartu yang diperlukan. |
| `resources/db/manual` | SQL manual migration yang direview dan tidak berjalan otomatis pada startup. |

---

# 13. Class/Module Responsibilities

| Package / Class | Tanggung jawab | Boleh bergantung pada | Tidak boleh dilakukan |
|---|---|---|---|
| `CardServiceApplication` | Bootstrapping Spring Boot. | Spring Boot config. | Menjalankan SQL migration atau mengambil secret langsung dari AWS. |
| `CardController` | Menangani API-CRD-01 dan API-CRD-02. | Card use cases, DTO, validation. | Menjalankan query JPA langsung atau memutasi saldo sendiri. |
| `InternalCardController` | Menangani INT-CRD-01 dan INT-CRD-02. | Card/payment use cases dan DTO. | Memiliki business logic debit di controller. |
| `ListCardsUseCase` | Mengambil daftar kartu dan memetakan hasil paginated. | Card repository port. | Mengakses tabel service lain. |
| `RegisterCardUseCase` | Memvalidasi hash dan mendaftarkan kartu. | Card repository port, UID hash validator. | Menambahkan saldo/top-up sebelum API contract diselaraskan. |
| `VerifyCardForTapInUseCase` | Memeriksa kartu, status, debounce, minimum balance. | Card repository port, Card domain policy. | Memeriksa session table atau menetapkan minimum balance sendiri. |
| `ChargeCardUseCase` | Memproses debit dan ledger secara atomik/idempotent. | Card/wallet repository ports, transaction manager. | Menghitung total bill atau mengubah charging session. |
| `Card` | Domain model kartu: ID, UID hash, saldo, status, last tap. | Java domain types. | Bergantung pada JPA/Spring. |
| `WalletTransaction` | Domain model charge attempt. | Java domain types. | Menjadi model TOPUP/REFUND aktif. |
| `CardRepository` | Port persistence kartu. | Card domain. | Mengekspos Spring Data/JPA API ke domain. |
| `WalletTransactionRepository` | Port pencarian/penyimpanan wallet ledger dan idempotency lookup. | Payment domain. | Query tabel di luar Card ownership. |
| `CardJpaEntity` | Mapping tabel `cards`. | Jakarta Persistence. | Dikirim ke frontend. |
| `WalletTransactionJpaEntity` | Mapping tabel `wallet_transactions`. | Jakarta Persistence. | Mengubah Session table. |
| `CardRepositoryAdapter` | Mengimplementasikan CardRepository. | Spring Data JPA, mapper. | Memuat business policy. |
| `WalletTransactionRepositoryAdapter` | Mengimplementasikan wallet ledger port. | Spring Data JPA. | Mengirim event/command ke ESP32. |
| DTO classes | Bentuk request/response API. | Bean Validation dan Java classes. | Menggunakan Java `record` atau mengekspos JPA entity. |
| Mapper | Konversi DTO/domain/entity. | DTO/domain/persistence classes. | Memuat business rule atau kalkulasi finansial. |

---

# 14. Design Patterns dan Transaction Boundary

## 14.1 Design Patterns

| Pattern | Penerapan | Alasan/batas |
|---|---|---|
| Dependency Injection | Constructor injection pada controller, use case, dan adapter. | Pola standar; hindari field injection. |
| Lightweight Hexagonal Architecture | Controller sebagai inbound adapter; repository adapter sebagai outbound adapter. | Memisahkan domain dari framework/persistence. |
| Repository | `CardRepository` dan `WalletTransactionRepository` ports/adapters. | Domain tidak bergantung langsung pada Spring Data. |
| DTO + Mapper | DTO class, domain object, dan JPA entity dipisah. | API tidak membocorkan persistence model. |
| Transactional boundary | `@Transactional` pada use case charge melalui application service. | Menjamin saldo dan ledger konsisten. |
| Row-level locking | Lock row kartu ketika charge untuk mencegah concurrent debit yang membuat saldo negatif. | Pilih implementasi JPA/PostgreSQL yang benar-benar memberi lock pada row saldo. |
| Idempotency | Lookup unique key sebelum mutasi, lalu simpan result attempt. | Mencegah debit ganda saat retry. |

Strategy/Factory/Builder tidak diwajibkan karena belum ada variasi algoritma atau konstruksi objek kompleks pada Card Service. Jangan memaksakan pattern yang tidak memberi manfaat.

## 14.2 Transaction Boundary untuk INT-CRD-02

Satu charge attempt harus menjadi satu transaksi database Card Service:

1. Cari `idempotency_key`. Jika sudah ada, kembalikan hasil tersimpan tanpa mutasi baru.
2. Ambil dan lock record kartu yang akan didebit (misalnya melalui PostgreSQL row lock / `SELECT ... FOR UPDATE`).
3. Validasi kartu dapat dikenakan charge dan saldo mencukupi.
4. Jika saldo cukup, update `cards.balance_rp` dan insert `wallet_transactions` `SUCCESS`.
5. Jika saldo kurang, jangan update `cards.balance_rp`; insert `wallet_transactions` `FAILED_INSUFFICIENT_BALANCE` dengan balance before/after sama.
6. Commit update saldo dan wallet ledger bersama-sama.
7. Kembalikan transaction result ke caller.

Jika salah satu operasi database gagal, seluruh perubahan saldo/ledger pada attempt tersebut harus rollback bersama-sama. Penolakan insufficient balance bukan error database; ia merupakan hasil bisnis yang tetap dicatat.

**PENDING:** ERD v0.4 belum memiliki unique partial index yang menjamin paling banyak satu wallet transaction `SUCCESS` untuk `session_id` yang sama. General business rule mewajibkan tidak ada pemotongan ganda. Penambahan constraint tersebut perlu review dan approval ERD. Sampai saat itu, Card Service wajib melakukan idempotency lookup dan pemeriksaan successful payment untuk session dalam batas transaction yang aman.

## 14.3 Register Card Transaction

Pendaftaran kartu harus atomik terhadap unique `uid_hash`. Jika dua request dengan hash yang sama terjadi bersamaan, hanya satu insert boleh sukses dan request lain dipetakan menjadi `ERR_CARD_ALREADY_EXISTS`.

---

# 15. DTO, Domain Model, Entity, dan Naming

## 15.1 DTO Convention

Semua Java request/response DTO menggunakan class biasa, bukan `record`.

| DTO class | Fungsi |
|---|---|
| `CardListItemResponse` | Item daftar kartu: ID, UID hash sesuai kebijakan exposure, saldo integer Rupiah, status, last tap. |
| `RegisterCardRequest` | Input registrasi kartu. Semantik `initialBalance` PENDING dan harus dihapus/direkonsiliasi. |
| `CardRegistrationResponse` | Hasil registrasi kartu. |
| `VerifyCardForTapInRequest` | Hash kartu dan minimum balance Tap In. |
| `VerifyCardForTapInResponse` | `isValid`, `cardId`, `currentBalance`, rejection code, message. |
| `ChargeCardRequest` | `cardId`, `sessionId`, `amount`, `idempotencyKey`. |
| `ChargeCardResponse` | Payment success, transaction ID, before/after balance, failure code, replay flag bila sesuai kontrak. |

## 15.2 Domain Model

- `Card`: identity, UID hash, balance, status, last tap, created/updated timestamps.
- `WalletTransaction`: identity, card ID, session ID, type, amount, before/after balance, status, idempotency key, timestamp.
- `CardStatus`: `ACTIVE`, `BLOCKED`.
- `WalletTrxType`: aktif hanya `CHARGE_PAYMENT`.
- `WalletTrxStatus`: `SUCCESS`, `FAILED_INSUFFICIENT_BALANCE`.

## 15.3 Validation

- `uidHash` harus tepat 64 karakter hexadecimal SHA-256.
- Jangan menyimpan UID mentah.
- Balance dan payment amount harus integer Rupiah dan tidak negatif.
- `cardId`, `sessionId`, dan `idempotencyKey` harus memenuhi format/required validation sesuai internal contract.
- `idempotencyKey` maksimum 100 karakter mengikuti ERD.
- `WalletTrxType` pada prototype hanya `CHARGE_PAYMENT`.

---

# 16. Database, YAML, dan Spring Cloud Config

## 16.1 Database Configuration

| Parameter | Nilai |
|---|---|
| PostgreSQL | Major version 18 |
| Database | `cazka` |
| Logical ownership | `cards`, `wallet_transactions` |
| ORM | Spring Data JPA + Hibernate |
| DDL mode | `validate` |
| Hikari maximum pool | `15` |
| Hikari minimum idle | `5` |
| Hikari connection timeout | `2000` ms |
| Virtual threads | Enabled |
| Migration | Manual SQL only |

## 16.2 YAML Baseline

Card Service menggunakan `application.yml`, bukan `application.properties`. Konfigurasi service-specific dan secret resolved diterima melalui Spring Cloud Config Server pada repository `infrastructure`.

Contoh konfigurasi non-secret lokal:

```yaml
server:
  port: 8085

spring:
  application:
    name: card-service
  threads:
    virtual:
      enabled: true
  jpa:
    hibernate:
      ddl-auto: validate
  datasource:
    url: jdbc:postgresql://${CAZKA_POSTGRES_HOST:localhost}:${CAZKA_POSTGRES_PORT:5432}/${CAZKA_POSTGRES_DATABASE:cazka}
    hikari:
      maximum-pool-size: 15
      minimum-idle: 5
      connection-timeout: 2000
```

`spring.datasource.username` dan `spring.datasource.password` disediakan sebagai resolved properties dari Spring Cloud Config. Card Service tidak mengambil AWS Secrets Manager secara langsung dan tidak memerlukan secret injection terpisah. Detail Config Client authentication dan property filtering mengikuti PENDING pada General & Engineering PRD.

Card Service tidak memerlukan konfigurasi AWS IoT Core karena tidak menjadi MQTT client.

## 16.3 Manual SQL Migration

Script disimpan pada `src/main/resources/db/manual/` dan dieksekusi manual, bukan saat startup. Script perlu mengikuti urutan database bersama yang telah dikoordinasikan dan migration procedure General & Engineering PRD.

Script yang diperlukan untuk logical ownership Card:

| Urutan service | Nama file contoh | Isi |
|---:|---|---|
| 1 | `001__create_cards_table.sql` | Membuat `cards`, unique constraint `uid_hash`, defaults, timestamps. |
| 2 | `002__create_wallet_transactions_table.sql` | Membuat `wallet_transactions`, FK ke `cards`, unique idempotency key, indexes. |
| 3 | `003__add_card_wallet_constraints.sql` | Non-negative checks dan constraint/index tambahan yang telah disetujui. |

Nama sequence aktual harus diperiksa terhadap migration log database tunggal `cazka` sebelum eksekusi agar tidak bentrok dengan script service lain. Contoh nama di atas bukan bukti bahwa nomor tersebut belum digunakan.

Setiap script wajib memuat:
- Tujuan dan tabel milik service yang berubah.
- Pre-check: keberadaan tabel/constraint/index dan kondisi data saat ini.
- SQL forward yang dapat direview.
- Post-check/validation query.
- Rollback/recovery note yang benar-benar dapat dijalankan; bila irreversible, jelaskan recovery plan.
- Catatan siapa dan kapan script dieksekusi.

Pull Request dan review wajib dilakukan sebelum personel berwenang mengeksekusi SQL secara manual pada database `cazka`. Hibernate tidak boleh melakukan `update`, `create`, atau `create-drop` pada runtime bersama.

---

## 16.4 Build dan Git Workflow

- Gunakan Maven Wrapper (`./mvnw`) dan Java 25.
- `groupId` mengikuti `com.cazka`; `artifactId` adalah `card-service`.
- Dependency version mengikuti Spring Boot 4.1.1 dependency management. Hindari versi dependency yang tidak dipin atau dependency yang tidak diperlukan.
- Perintah validasi lokal standar: `./mvnw clean verify`.
- Formatting Java menggunakan Google Java Format melalui Spotless sesuai General & Engineering PRD.
- Gunakan Conventional Commits, misalnya `feat(card): implement card registration`, `fix(payment): prevent duplicate card debit`, dan `test(card): cover tap-in validation`.
- Branch mengikuti konvensi global, misalnya `feat/CRD-01-card-list`, `fix/CRD-02-idempotent-charge`, dan `test/CRD-03-insufficient-balance`.
- Perubahan masuk melalui Pull Request dan harus direview; perubahan API/ERD/Enum yang terkait wajib disertai reconciliation.

# 17. Security dan Privacy Requirements

| ID | Requirement | Verification |
|---|---|---|
| CRD-SEC-001 | Simpan hanya SHA-256 UID hash, bukan raw RFID UID. | DB inspection. |
| CRD-SEC-002 | Jangan tampilkan UID hash penuh di log aplikasi. | Log inspection. |
| CRD-SEC-003 | Public API hanya dapat dipanggil OWNER/OPERATOR sesuai API Schema. | Negative authorization test. |
| CRD-SEC-004 | Internal API hanya dapat dipanggil oleh Core Service identity yang sah melalui internal security mechanism. | Internal API authorization test. |
| CRD-SEC-005 | Tidak ada endpoint top-up/refund pada prototype. | API route/security review. |
| CRD-SEC-006 | Saldo tidak boleh dimutasi dari dashboard melalui field yang belum disetujui. | API contract test. |
| CRD-SEC-007 | Datasource credential diterima melalui Spring Cloud Config; service tidak memiliki akses langsung ke AWS Secrets Manager. | Configuration/IAM review. |
| CRD-SEC-008 | Password, bearer token, secret, dan credential tidak dicatat. | Log inspection. |
| CRD-SEC-009 | Card Service hanya memiliki akses database sesuai logical table ownership setelah database role/GRANT final ditetapkan. | DB privilege review. |
| CRD-SEC-010 | Charge amount, idempotency, dan balance changes divalidasi di backend; tidak mempercayai nilai dari frontend. | API/internal contract test. |

UID hash tidak boleh dianggap sebagai informasi publik. Ia tetap merupakan identifier yang harus dibatasi exposure-nya, walaupun bukan UID fisik.

---

# 18. Error Handling

## 18.1 Public API Error Mapping

| HTTP | Error code | Trigger | Behavior |
|---:|---|---|---|
| 400 | `ERR_INVALID_PAGINATION` | Query pagination tidak valid pada API-CRD-01. | Request ditolak dengan error envelope umum. |
| 400 | `ERR_INVALID_UID_HASH` | Hash bukan hexadecimal SHA-256 sepanjang 64 karakter. | Request ditolak; tidak ada insert. |
| 409 | `ERR_CARD_ALREADY_EXISTS` | UID hash sudah ada. | Tidak membuat kartu duplikat. |
| 401 | `ERR_UNAUTHORIZED` | Access token tidak valid/tidak ada. | Request ditolak. |
| 403 | Error forbidden sesuai API security catalog | Role tidak diizinkan. | Request ditolak. Kode final harus sama dengan API Schema/Gateway convention. |

## 18.2 Internal API Business Rejections

| Internal API | Rejection code | Trigger |
|---|---|---|
| INT-CRD-01 | `REJECTED_UNREGISTERED_CARD` | UID hash tidak ditemukan. |
| INT-CRD-01 | `REJECTED_CARD_BLOCKED` | Status kartu `BLOCKED`. |
| INT-CRD-01 | `REJECTED_LOW_BALANCE` | Balance kurang dari minimum Tap In. |
| INT-CRD-01 | `REJECTED_DEBOUNCE_TAP` | Tap dilakukan terlalu cepat. |
| INT-CRD-02 | `REJECTED_LOW_BALANCE` | Saldo kurang dari amount total bill. |
| INT-CRD-02 | Idempotent replay | Idempotency key sudah pernah diproses; kembalikan hasil yang tersimpan. |

Card Service harus membedakan business rejection dari infrastructure failure. Database unavailable bukan `REJECTED_LOW_BALANCE`; ia adalah kegagalan layanan yang tidak boleh membuat transaksi seolah-olah berhasil.

---

# 19. Logging, Audit, dan Observability

## 19.1 Logging Standard

Gunakan Logback + SLF4J dengan structured JSON encoder dan MDC sesuai General & Engineering PRD. Setiap log Card Service minimal mengikuti field global seperti `timestamp`, `level`, `service`, `environment`, `logger`, `message`, `requestId`, `traceId`, `operation`, `durationMs`, dan `outcome` jika relevan.

`service` harus bernilai `card-service`. `requestId` diteruskan dengan `X-Request-Id`; trace context diteruskan melalui OpenTelemetry.

## 19.2 Operation Log Map

| Operation | Level normal | Level rejection/failure | Context fields aman |
|---|---|---|---|
| `CARD_LIST` | INFO/DEBUG sesuai volume | WARN untuk validation failure | requestId, actor user ID, page, limit, status filter, result count. |
| `CARD_REGISTER` | INFO | WARN untuk duplicate/invalid hash | requestId, actor user ID, internal cardId jika tersedia, outcome. Jangan log uidHash. |
| `CARD_VERIFY_TAP_IN` | DEBUG/INFO sesuai volume | WARN untuk unregistered/blocked/low balance/debounce | requestId, operation, masked card reference/internal cardId, rejection code. Jangan log uidHash penuh. |
| `CARD_CHARGE` | INFO untuk hasil final | WARN untuk insufficient balance; ERROR untuk DB/infrastructure failure | requestId, traceId, cardId, sessionId, transactionId, idempotency correlation yang sudah dimasking, outcome. Hindari raw secret dan full payload. |
| `CARD_IDEMPOTENT_REPLAY` | INFO | WARN jika key dipakai ulang dengan payload berbeda setelah kebijakan final | requestId, transactionId, sessionId, replay flag; jangan log raw sensitive key bila tidak diperlukan. |
| `CARD_STATUS_CHANGE` | INFO bila tersedia | WARN/ERROR sesuai kegagalan | actor, cardId, old/new status, reason setelah status workflow disetujui. |

## 19.3 Redaction Rules

Jangan mencatat:
- Raw UID RFID.
- Full `uidHash`.
- Password, access/refresh token, Authorization header utuh.
- AWS credential, datasource password, atau secret dari Config Server.
- Seluruh request/response body secara otomatis.

## 19.4 Audit vs Wallet Ledger

- `wallet_transactions` adalah ledger finansial untuk charge attempt, bukan pengganti application log.
- `cards.status` dapat berubah menjadi ACTIVE/BLOCKED, tetapi ERD v0.4 belum memiliki `card_audit_logs` dan API Schema belum menyediakan endpoint block/unblock. Mekanisme audit status change harus difinalisasi sebelum workflow status dimplementasikan.
- Jangan membuat tabel audit baru tanpa approval ERD.

## 19.5 Metrics dan Tracing

Metrics yang relevan:
- Jumlah card registration berhasil/gagal.
- Jumlah Tap In verification valid dan rejection per code.
- Jumlah charge attempts sukses/insufficient/error.
- Idempotent replay count.
- Charge processing latency.
- Database operation latency/error.

Jangan memasukkan `uidHash` sebagai metric label karena high-cardinality dan sensitif. Instrumentation memakai Micrometer + OpenTelemetry; backend observability menggunakan Amazon CloudWatch Logs/Metrics dan AWS X-Ray/CloudWatch Transaction Search sesuai baseline.

---

# 20. Configuration dan Runtime

## 20.1 Runtime Environment

Hanya ada satu runtime environment prototype: `development`. Test memakai database/resource/credential terisolasi atau Testcontainers, bukan runtime environment tambahan.

## 20.2 Configuration Matrix

| Property / variable | Purpose | Value/format | Owner | Status |
|---|---|---|---|---|
| `server.port` | Port Card Service | `8085` | Card Service | DISETUJUI |
| `spring.application.name` | Application name | `card-service` | Card Service | DISETUJUI |
| `spring.threads.virtual.enabled` | Mengaktifkan virtual threads | `true` | Card Service | DISETUJUI |
| `spring.datasource.url` | URL PostgreSQL | `jdbc:postgresql://${CAZKA_POSTGRES_HOST}:${CAZKA_POSTGRES_PORT}/${CAZKA_POSTGRES_DATABASE}` | Spring Cloud Config | DISETUJUI |
| `spring.datasource.username` | DB username | Secret property resolved dari Config Server | Spring Cloud Config | DISETUJUI |
| `spring.datasource.password` | DB password | Secret property resolved dari Config Server | Spring Cloud Config | DISETUJUI |
| `spring.datasource.hikari.maximum-pool-size` | Maksimum connection pool | `15` | Card Service | DISETUJUI |
| `spring.datasource.hikari.minimum-idle` | Minimum idle connection | `5` | Card Service | DISETUJUI |
| `spring.datasource.hikari.connection-timeout` | Connection timeout ms | `2000` | Card Service | DISETUJUI |
| `spring.jpa.hibernate.ddl-auto` | Validasi schema | `validate` | Card Service | DISETUJUI |
| Debounce interval | Tap debounce window | Contoh API memberi pesan 3 detik; sumber nilai/config masih perlu diputuskan | Card/Core | PENDING |
| Config Server client authentication | Identitas service saat mengambil remote properties | Mekanisme mengikuti General PRD | Infrastructure | PENDING |

Card Service tidak membutuhkan AWS IoT endpoint, MQTT port, device certificate, atau private key. Service tidak mengambil secret secara langsung dari AWS Secrets Manager.

---

# 21. Testing Strategy dan Test Matrix

Gunakan standar CAZKA:
- Unit test: JUnit 5 dan Mockito.
- Integration test: Spring Boot Test dan Testcontainers.
- API contract test berdasarkan API Schema yang telah direkonsiliasi.
- Internal contract test untuk INT-CRD-01 dan INT-CRD-02.
- Database khusus test dan data fixture; jangan gunakan credential produksi.

## 21.1 Unit Tests

| Test ID | Scenario | Expected result |
|---|---|---|
| CRD-UT-001 | UID hash 64 hex valid. | Validator menerima. |
| CRD-UT-002 | UID hash kurang/lebih dari 64 karakter. | Validation failure. |
| CRD-UT-003 | UID hash berisi non-hex. | Validation failure. |
| CRD-UT-004 | Mendaftarkan UID hash baru. | Card dibuat status ACTIVE dengan saldo sesuai keputusan registration/seed final. |
| CRD-UT-005 | UID hash sudah terdaftar. | `ERR_CARD_ALREADY_EXISTS`. |
| CRD-UT-006 | Verify Tap In kartu tidak ditemukan. | `REJECTED_UNREGISTERED_CARD`. |
| CRD-UT-007 | Verify Tap In kartu BLOCKED. | `REJECTED_CARD_BLOCKED`. |
| CRD-UT-008 | Verify Tap In saldo di bawah minimum. | `REJECTED_LOW_BALANCE`. |
| CRD-UT-009 | Verify Tap In berada dalam debounce window. | `REJECTED_DEBOUNCE_TAP`. |
| CRD-UT-010 | Verify Tap In valid. | `isValid=true`, cardId dan balance dikembalikan. |
| CRD-UT-011 | Charge saldo cukup. | Balance turun sesuai amount dan transaksi SUCCESS. |
| CRD-UT-012 | Charge saldo kurang. | Status FAILED_INSUFFICIENT_BALANCE; balance tidak berubah. |
| CRD-UT-013 | Charge idempotency key sudah ada. | Hasil lama dikembalikan; tidak ada debit baru. |
| CRD-UT-014 | Saldo sebelum charge bernilai 0. | Tidak dapat menghasilkan saldo negatif. |
| CRD-UT-015 | Dua charge paralel terhadap kartu yang sama. | Hasil terserialisasi; saldo tidak negatif dan tidak ada debit ganda. |

## 21.2 Integration Tests

| Test ID | Scenario | Expected result |
|---|---|---|
| CRD-IT-001 | GET `/api/v1/cards` tanpa filter. | Daftar kartu sesuai response envelope. |
| CRD-IT-002 | GET cards filter status ACTIVE. | Hanya kartu ACTIVE. |
| CRD-IT-003 | GET cards dengan page 0/invalid. | HTTP 400 `ERR_INVALID_PAGINATION`. |
| CRD-IT-004 | POST card dengan hash valid dan belum terdaftar. | Registrasi berhasil mengikuti kontrak yang telah diselaraskan. |
| CRD-IT-005 | POST card dengan hash yang sama dua kali. | Request kedua 409 `ERR_CARD_ALREADY_EXISTS`. |
| CRD-IT-006 | POST card dengan hash tidak valid. | HTTP 400 `ERR_INVALID_UID_HASH`. |
| CRD-IT-007 | OWNER mengakses API-CRD-01/02. | Diizinkan. |
| CRD-IT-008 | OPERATOR mengakses API-CRD-01/02. | Diizinkan sesuai API Schema. |
| CRD-IT-009 | Role yang tidak diizinkan mengakses API-CRD-02. | Ditolak backend. |
| CRD-IT-010 | INT-CRD-01 kartu valid, balance cukup, tidak debounce. | `isValid=true`. |
| CRD-IT-011 | INT-CRD-01 kartu belum terdaftar. | `REJECTED_UNREGISTERED_CARD`. |
| CRD-IT-012 | INT-CRD-01 kartu BLOCKED. | `REJECTED_CARD_BLOCKED`. |
| CRD-IT-013 | INT-CRD-01 balance kurang dari minimum. | `REJECTED_LOW_BALANCE`. |
| CRD-IT-014 | INT-CRD-01 tap terlalu cepat. | `REJECTED_DEBOUNCE_TAP`. |
| CRD-IT-015 | INT-CRD-02 charge berhasil. | Satu wallet transaction SUCCESS dan balance terpotong tepat sekali. |
| CRD-IT-016 | INT-CRD-02 insufficient balance. | Failed ledger tercatat; balance_before = balance_after; balance kartu tidak berubah. |
| CRD-IT-017 | INT-CRD-02 request sama dan idempotency key sama diulang. | Replay result; tidak ada mutasi kedua. |
| CRD-IT-018 | Database failure ketika charge transaction berjalan. | Seluruh perubahan saldo/ledger rollback. |
| CRD-IT-019 | Dua request charge paralel pada kartu yang sama. | Row lock/transaction boundary menjaga integritas saldo. |
| CRD-IT-020 | Request melalui API Gateway dengan X-Request-Id. | Request ID konsisten pada Gateway dan Card logs. |

## 21.3 Contract Tests

- `API-CRD-01` dan `API-CRD-02` method, path, role, query/body, response envelope, error code sesuai API Schema hasil reconciliation.
- `API-CRD-02` tidak boleh diam-diam menjadi top-up endpoint.
- `INT-CRD-01` memvalidasi status, debounce, minimum balance; nilai uang integer Rupiah.
- `INT-CRD-02` memuat cardId, sessionId, amount, idempotencyKey; hasil charge dan insufficient balance sesuai kontrak.
- `API-CRD-03` tidak tersedia.
- JSON tidak mengirim decimal/floating point untuk balance/amount.

## 21.4 Security dan Resilience Tests

- Raw UID tidak ada di database atau log.
- UID hash tidak dicatat utuh pada log.
- Unauthorized role ditolak.
- Secret tidak tersimpan di source/YAML/log.
- Database connection gagal tidak menyebabkan charge dianggap sukses.
- Retry tidak membuat debit ganda.
- Double submission dengan idempotency key sama mengembalikan transaction result terdahulu.
- Concurrent charge tidak membuat saldo negatif.

---

# 22. Non-Functional Requirements

| ID | Kategori | Requirement | Status/Verification |
|---|---|---|---|
| CRD-NFR-001 | Integrity | Balance dan wallet ledger sukses harus konsisten secara atomik. | Wajib; integration test. |
| CRD-NFR-002 | Idempotency | Charge tidak boleh diproses lebih dari sekali untuk idempotency key yang sama. | Wajib; duplicate test. |
| CRD-NFR-003 | Concurrency | Concurrent charge tidak boleh membuat balance negatif atau debit ganda. | Wajib; concurrency test. |
| CRD-NFR-004 | Security | UID hash, secret, dan token tidak bocor ke log. | Wajib; log/security review. |
| CRD-NFR-005 | Traceability | Payment attempt dapat ditelusuri dengan transactionId, sessionId, idempotency correlation, dan requestId. | Wajib; log/ledger inspection. |
| CRD-NFR-006 | Compatibility | API/internal contracts konsisten dengan schema dan money integer convention. | Wajib; contract test. |
| CRD-NFR-007 | Maintainability | Konfigurasi YAML diperoleh melalui Spring Cloud Config; database schema divalidasi Hibernate. | Wajib; configuration test. |
| CRD-NFR-008 | Observability | Latency/error/rejection/charge outcomes dapat dipantau melalui metrics, logs, traces. | Wajib; observability test. |
| CRD-NFR-009 | Performance | Target latency dan throughput belum ditetapkan. | PENDING; ukur pada prototype. |
| CRD-NFR-010 | Availability | Target availability/RTO/RPO belum ditetapkan. | PENDING pada General PRD. |

---

# 23. Acceptance Criteria dan Definition of Done

Card Service memenuhi PRD ini apabila:

1. `API-CRD-01` dapat menampilkan daftar kartu dan filter status sesuai kontrak.
2. `API-CRD-02` dapat mendaftarkan kartu dengan validasi SHA-256 64 karakter dan unique UID hash; semantik saldo awal telah direkonsiliasi.
3. Tidak terdapat route `API-CRD-03` atau mekanisme top-up.
4. `INT-CRD-01` mengembalikan hasil validasi status, debounce, dan minimum balance dengan rejection code sesuai kontrak.
5. Minimum balance hanya dicek pada Tap In.
6. `INT-CRD-02` memotong saldo secara atomik saat saldo cukup.
7. Insufficient balance tercatat sebagai `FAILED_INSUFFICIENT_BALANCE` dan tidak mengubah saldo.
8. `wallet_transactions` mencatat amount, before/after balance, session ID, idempotency key, status, dan timestamp.
9. Duplicate request tidak menyebabkan debit ganda.
10. Saldo tidak dapat menjadi negatif.
11. Seluruh nilai uang memakai integer Rupiah.
12. Card Service hanya mengakses tabel yang menjadi logical ownership-nya pada database `cazka`.
13. DTO Java menggunakan class biasa, bukan record.
14. Configuration menggunakan YAML dan Spring Cloud Config; service tidak membaca AWS Secrets Manager langsung.
15. Logback structured JSON, MDC, redaction, metrics, dan tracing diterapkan.
16. Unit, integration, contract, concurrency, dan security tests yang relevan lulus.
17. Status Card API, initialBalance semantics, status-change audit, dan extra payment constraints yang masih PENDING telah diselesaikan sebelum fitur terkait dinyatakan final.

---

# 24. Risks dan Mitigations

| Risk ID | Risiko | Dampak | Mitigasi |
|---|---|---|---|
| CRD-R-001 | `initialBalance` masih tercantum di API-CRD-02 padahal saldo demo di-seed manual. | Registration API berpotensi menjadi jalur top-up terselubung atau kontrak ambigu. | Reconcile API Schema; hapus field atau tetapkan secara eksplisit sebelum implementasi. |
| CRD-R-002 | Retry charge tidak memakai idempotency key konsisten. | Saldo dapat terpotong lebih dari sekali. | Unique key, transaction boundary, replay result, contract tests. |
| CRD-R-003 | Concurrent charge pada satu kartu tidak dilindungi row lock. | Race condition dan saldo tidak konsisten. | Lock row balance dalam transaksi dan concurrency tests. |
| CRD-R-004 | Card status BLOCKED berubah ketika session masih ACTIVE. | Pemilik kartu mungkin tidak dapat Tap Out normal. | Definisikan status transition policy dan prosedur manual unlock; detail masih PENDING. |
| CRD-R-005 | Status ACTIVE/BLOCKED tidak memiliki API dan audit persistence yang final. | Status dapat berubah tanpa jejak yang memadai. | Finalisasi authorized status-change flow dan audit table/API sebelum implementasi workflow. |
| CRD-R-006 | Satu database digunakan semua service tanpa pembatasan GRANT. | Service dapat mengakses tabel domain service lain. | Finalisasi database roles dan grants least-privilege. |
| CRD-R-007 | Failed insufficient attempt dan retry sesudah saldo ditambah tidak membedakan key. | Retry dapat terus mengembalikan failure lama atau berisiko debit ganda. | Definisikan key teknis vs payment-attempt baru; gunakan key baru untuk attempt bisnis baru. |
| CRD-R-008 | Wallet ledger tidak menjamin satu SUCCESS per session melalui constraint DB. | Request dengan key berbeda berpotensi menghasilkan dua debit untuk session sama. | Review penambahan partial unique index per session; PENDING pada ERD. |

---

# 25. Pending Decisions dan Open Issues

| ID | Pertanyaan/keputusan | Dampak | Status |
|---|---|---|---|
| CRD-P-001 | Hapus atau definisikan ulang `initialBalance` pada API-CRD-02 agar sesuai dengan manual DB seeding. | Registration contract dan saldo awal kartu. | PENDING; blocker kontrak registration. |
| CRD-P-002 | Apakah API-CRD-01 response menampilkan `uidHash` penuh atau masked representation? | Privacy dan dashboard data exposure. | PENDING; API Schema saat ini memberi contoh hash penuh. |
| CRD-P-003 | Mekanisme API/operasi untuk mengubah CardStatus ACTIVE/BLOCKED. | Tidak ada public endpoint status update pada API Schema saat ini. | PENDING; jangan menambahkan endpoint tanpa approval. |
| CRD-P-004 | Audit persistence untuk perubahan CardStatus. | General FR-CARD-02 meminta perubahan status tercatat, tetapi ERD belum memiliki card audit table. | PENDING; perlu review ERD. |
| CRD-P-005 | Debounce interval final dan sumber konfigurasi (fixed atau configurable). | Tap validation behavior. | PENDING; API example menyebut 3 detik. |
| CRD-P-006 | Aturan update `last_tap_at` pada registered-card attempt yang ditolak/diterima. | Konsistensi debounce dan retry. | PENDING. |
| CRD-P-007 | Perilaku idempotency key sama dengan payload berbeda. | Conflict semantics dan security. | PENDING; rekomendasi tolak sebagai conflict. |
| CRD-P-008 | Unique successful charge per `session_id` pada database. | Perlindungan terhadap duplicate payment dengan key berbeda. | PENDING; review partial unique index/ERD. |
| CRD-P-009 | Bagaimana Card Service harus bereaksi jika status kartu berubah menjadi BLOCKED ketika session masih ACTIVE. | Tap Out/akses fisik dan penanganan pelanggan. | PENDING. |
| CRD-P-010 | Database role dan GRANT khusus Card Service. | Least-privilege access pada database bersama. | PENDING pada General & Engineering PRD. |
| CRD-P-011 | Retention period wallet ledger dan log. | Storage dan audit policy. | PENDING. |

---

# 26. Reconciliation Checklist

| Artefak | Tindakan |
|---|---|
| General & Engineering PRD | Mengacu pada FR-CARD-01..04, money integer, satu database `cazka`, no top-up, seed manual, service logical ownership, Spring Cloud Config, Logback. |
| API Schema | Pertahankan API-CRD-01/02 dan INT-CRD-01/02; ubah semua field uang menjadi integer; selesaikan `initialBalance`; pastikan API-CRD-03 dihapus/nonaktif. |
| ERD | Pertahankan `cards` dan `wallet_transactions`; semua uang integer Rupiah; logical reference sessionId; review partial unique index satu successful charge per session dan card status audit. |
| Enum Catalog | `CardStatus`: ACTIVE/BLOCKED; active `WalletTrxType`: CHARGE_PAYMENT saja; `WalletTrxStatus`: SUCCESS/FAILED_INSUFFICIENT_BALANCE; TOPUP/REFUND tidak aktif. |
| MQTT Catalog | Tap event dan rejection code tetap menjadi alur Core/ESP32. Card Service bukan MQTT publisher/subscriber. |
| Billing Service PRD | Card menerima nilai total bill dari Core setelah Billing calculation; tidak menghitung biaya. |
| Session Service PRD | Session ID adalah logical reference. Core/Session memverifikasi card ownership sebelum charge dan mencatat tap result. |

---

# 27. Glossary

| Istilah | Definisi |
|---|---|
| Card UID | Identifier fisik kartu RFID; tidak disimpan sebagai raw value. |
| UID hash | SHA-256 hash dari UID fisik kartu, 64 karakter hexadecimal. |
| Card balance | Saldo simulasi kartu, integer Rupiah. |
| Tap In | Tap RFID untuk memulai charging session. |
| Tap Out | Tap RFID pemilik session untuk menyelesaikan sesi dan membayar. |
| Minimum balance | Saldo minimum yang harus dipenuhi saat Tap In. |
| Debounce | Interval untuk menolak tap berulang terlalu cepat. |
| Charge payment | Pemotongan saldo pada Tap Out. |
| Wallet ledger | Catatan percobaan charge dan hasil mutasi saldo. |
| Idempotency key | Identifier untuk memastikan retry request tidak menyebabkan debit ganda. |
| Insufficient balance | Kondisi saldo kartu lebih kecil daripada amount tagihan. |
| Logical ownership | Batas kepemilikan tabel/domain per service meski seluruh tabel berada di database fisik yang sama. |

---

# 28. Review Notes

1. PRD ini menggunakan API Schema yang tersedia sebagai source untuk `API-CRD-01`, `API-CRD-02`, `INT-CRD-01`, dan `INT-CRD-02`; endpoint top-up dikeluarkan dari scope.
2. Struktur data mengikuti ERD v0.4 (`cards` dan `wallet_transactions`) tanpa menambahkan tabel baru.
3. Saldo awal demo mengikuti keputusan manual database seeding. Karena API-CRD-02 lama menyertakan `initialBalance`, perlu perubahan API Schema sebelum kontrak registration dapat dinyatakan final.
4. General FR-CARD-02 meminta perubahan status ACTIVE/BLOCKED tercatat, tetapi tidak ada card audit table atau status update endpoint pada ERD/API saat ini. Item tersebut tetap PENDING.
5. Idempotency dan atomic debit merupakan requirement wajib. Penambahan unique constraint satu successful transaction per session perlu approval ERD sebelum menjadi schema final.
