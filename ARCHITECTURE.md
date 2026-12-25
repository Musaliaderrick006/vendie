# Vendie Architecture (Stage 1)

- **Module layout:** Single `:app` module for low-RAM build speed, organized into `core/`, `domain/`, `data/`, and `feature/`.
- **Pattern:** Clean Architecture + MVVM (`StateFlow`, Coroutines).
- **Persistence:** Offline-first Room (`vendie.db`), scoped by `businessId` and owner/membership records.
- **Backend policy:** No Firebase dependency. Future sync targets self-hosted Appwrite via `WorkManager`.