# Known Issues

- DirectoryScreen, split-payment entry, and reversal actions still need final route wiring into MainActivity / ActivityScreen.
- TransactionItem (multi-line sales with historical cost/price snapshots) and Orders/Jobs/Appointments are not yet implemented.
- WorkManager background sync worker and self-hosted Appwrite adapter are not yet implemented (queue table sync_operations is ready).
- English/Swahili (values-sw) localization, encrypted token storage, account/data deletion flow, Room migration instrumented tests, and signed release APK remain pending.