<<<<<<< HEAD
# YouthMarket — Addis Ababa Multi-Vendor Marketplace

YouthMarket is a full-stack multi-vendor e-commerce marketplace built for Ethiopia (initially targeting Addis Ababa), featuring:
- **4 Distinct Roles**: Customer, Seller, Delivery Person, and Administrator (public admin registration is strictly disabled).
- **Multi-Vendor Order Splitting**: One main customer order splits into independent per-seller orders and independent delivery tracking records.
- **Configurable 2% Commission**: Calculated on product subtotals (excluding delivery fees by default) using `BigDecimal` arithmetic.
- **Chapa Payment Integration**: Abstracted via `PaymentGateway` with backend-only `/transaction/verify/{tx_ref}` verification and idempotent webhook handling.

## Project Structure
- `youthmarket-frontend/` — React.js + Vite + Tailwind CSS + Axios + React Router + Lucide React
- `youthmarket-backend/` — Java 21 + Spring Boot 3.4.1 + Spring Security + JWT + Spring Data JPA + Flyway + PostgreSQL

## Setup Instructions

### 1. Database (PostgreSQL / Supabase)
1. Create a PostgreSQL database (or Supabase project).
2. Copy `youthmarket-backend/.env.example` to `youthmarket-backend/.env` and set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `CHAPA_SECRET_KEY`.
3. Flyway migrations in `youthmarket-backend/src/main/resources/db/migration/` (`V1__init_schema.sql` and `V2__seed_roles_and_settings.sql`) will run automatically on startup.

### 2. Backend (`youthmarket-backend`)
```bash
cd youthmarket-backend
# Ensure JAVA_HOME points to JDK 21+
./mvnw spring-boot:run
```

### 3. Frontend (`youthmarket-frontend`)
```bash
cd youthmarket-frontend
cp .env.example .env
npm install
npm run dev
```

## Chapa Split-Payment Architecture Note
Chapa's standard `/v1/transaction/initialize` API supports a single `subaccounts[id]` per transaction. For a multi-vendor cart with multiple independent sellers in a single checkout, YouthMarket collects the full checkout amount into the platform's Chapa merchant account, verifies the payment on the backend via `/v1/transaction/verify/{tx_ref}`, and records each seller's 2% commission and net earnings in `commissions` and `seller_balances` for scheduled payouts (`payouts`).
=======
# YouthMarket
Writing  YouthMarket is an online marketplace that connects young entrepreneurs, local sellers, and customers. It provides a platform to buy and sell products easily, promote youth-owned businesses, and support entrepreneurship and economic growth.
>>>>>>> origin/main
