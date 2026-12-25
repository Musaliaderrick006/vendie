# Vendie Database Design (Stage 1 Foundation)

- `users`: `id` (UUID), `fullName`, `email` (unique), `phone`, `createdAtEpochMs`.
- `businesses`: `id` (UUID), `ownerId` (FK -> `users.id`), `name`, `category`, `description`, `country`, `currencyCode`, `locationLabel`, `isActive`, `createdAtEpochMs`.
- `business_members`: `id` (UUID), `businessId` (FK -> `businesses.id`), `userId` (FK -> `users.id`), `role` (`OWNER`, `MANAGER`, `ATTENDANT`), `isActive`.