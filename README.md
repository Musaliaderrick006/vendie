# Vendie — Offline-First Android Business OS

Vendie is a Kotlin + Jetpack Compose + Room offline-first operating companion built for small, informal, and independent businesses.

## Key Features
- **Local Auth & Multi-Business Scoping:** Salted PBKDF2-HMAC-SHA256 password hashing, persistent sessions via `SessionStore`, and strict `activeBusinessId` isolation with `CASCADE` foreign keys.
- **Catalog & Atomic Stock Movements:** Product/service catalog with SKU, cost/selling pricing, low-stock thresholds, restock/deduction tracking, and movement history.
- **Sales, Expenses & Credit Ledger:** Atomic `@Transaction` recording of cash, mobile money, bank transfer, and credit sales with automatic stock deduction and partial/full credit settlement.
- **Live KPIs & Insights:** Real-time net cashflow, expenses, open credit, inventory valuation, payment method breakdowns, and one-tap CSV export to clipboard.
- **Team & Roles:** Business-scoped member management (`OWNER` protected against removal/demotion) backed by `BusinessMemberDao`.
- **Fintech Design System:** Emerald/Amber palette (`#0F5C4A` / `#D97706`) on a soft slate canvas (`#F3F5F7`) with rounded elevated cards (`16.dp`–`24.dp`).

## Tech Stack
- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- Room (v4 schema with explicit migrations), Coroutines, `StateFlow`
- JUnit unit tests for catalog, credit capping, and business analytics