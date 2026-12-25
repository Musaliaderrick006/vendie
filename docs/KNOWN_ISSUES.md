# Known Issues

- Pre-patch MIGRATION_2_3 omitted stock_movements (fixed in this step; add automated migration test coverage).
- Sales currently record single-payment entries rather than separate multi-payment split rows.
- Customers, suppliers, orders/jobs, reversals, and WorkManager sync queue are not yet implemented.