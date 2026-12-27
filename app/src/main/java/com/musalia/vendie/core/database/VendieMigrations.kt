package com.musalia.vendie.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object VendieMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Reserved for v1 -> v2 schema evolution
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `catalog_items` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `sku` TEXT,
                    `unitLabel` TEXT NOT NULL,
                    `costPriceCents` INTEGER NOT NULL,
                    `sellingPriceCents` INTEGER NOT NULL,
                    `quantityOnHand` REAL NOT NULL,
                    `lowStockThreshold` REAL NOT NULL,
                    `isActive` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_catalog_items_businessId` ON `catalog_items` (`businessId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `stock_movements` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `catalogItemId` TEXT NOT NULL,
                    `type` TEXT NOT NULL,
                    `quantityDelta` REAL NOT NULL,
                    `note` TEXT,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`catalogItemId`) REFERENCES `catalog_items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_businessId` ON `stock_movements` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_catalogItemId` ON `stock_movements` (`catalogItemId`)")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `ledger_entries` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `type` TEXT NOT NULL,
                    `paymentMethod` TEXT NOT NULL,
                    `amountCents` INTEGER NOT NULL,
                    `catalogItemId` TEXT,
                    `quantity` REAL,
                    `customerName` TEXT,
                    `note` TEXT,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`catalogItemId`) REFERENCES `catalog_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_entries_businessId` ON `ledger_entries` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_entries_catalogItemId` ON `ledger_entries` (`catalogItemId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_entries_businessId_createdAtEpochMs` ON `ledger_entries` (`businessId`, `createdAtEpochMs`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `credit_accounts` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `customerName` TEXT NOT NULL,
                    `phone` TEXT,
                    `totalOwedCents` INTEGER NOT NULL,
                    `balanceRemainingCents` INTEGER NOT NULL,
                    `status` TEXT NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_credit_accounts_businessId` ON `credit_accounts` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_credit_accounts_businessId_customerName` ON `credit_accounts` (`businessId`, `customerName`)")
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `customers` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `phone` TEXT,
                    `notes` TEXT,
                    `isActive` INTEGER NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_businessId` ON `customers` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_businessId_name` ON `customers` (`businessId`, `name`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `suppliers` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `phone` TEXT,
                    `supplyFocus` TEXT,
                    `notes` TEXT,
                    `isActive` INTEGER NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_businessId` ON `suppliers` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_businessId_name` ON `suppliers` (`businessId`, `name`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `payments` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `transactionRefId` TEXT NOT NULL,
                    `amountCents` INTEGER NOT NULL,
                    `method` TEXT NOT NULL,
                    `reference` TEXT,
                    `paidAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_businessId` ON `payments` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_transactionRefId` ON `payments` (`transactionRefId`)")
        }
    }

        val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sync_operations` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `operationType` TEXT NOT NULL,
                    `recordId` TEXT NOT NULL,
                    `idempotencyKey` TEXT NOT NULL,
                    `status` TEXT NOT NULL,
                    `retryCount` INTEGER NOT NULL,
                    `lastError` TEXT,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sync_operations_businessId` ON `sync_operations` (`businessId`)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_sync_operations_idempotencyKey` ON `sync_operations` (`idempotencyKey`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_sync_operations_businessId_status` ON `sync_operations` (`businessId`, `status`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `audit_events` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `userId` TEXT,
                    `action` TEXT NOT NULL,
                    `recordRef` TEXT,
                    `details` TEXT,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_events_businessId` ON `audit_events` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_events_businessId_createdAtEpochMs` ON `audit_events` (`businessId`, `createdAtEpochMs`)")
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `work_items` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `kind` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `customerName` TEXT,
                    `status` TEXT NOT NULL,
                    `estimatedAmountCents` INTEGER,
                    `scheduledAtEpochMs` INTEGER,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_items_businessId` ON `work_items` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_items_businessId_status` ON `work_items` (`businessId`, `status`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_work_items_businessId_createdAtEpochMs` ON `work_items` (`businessId`, `createdAtEpochMs`)")
        }
    }


    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `business_profiles` (
                    `businessId` TEXT NOT NULL,
                    `tagline` TEXT,
                    `locationLabel` TEXT,
                    `shareLocation` INTEGER NOT NULL,
                    `shareOperatingHistory` INTEGER NOT NULL,
                    `sharePerformanceIndicators` INTEGER NOT NULL,
                    `shareContactDetails` INTEGER NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`businessId`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_business_profiles_businessId` ON `business_profiles` (`businessId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `transaction_items` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `ledgerEntryId` TEXT NOT NULL,
                    `catalogItemId` TEXT,
                    `label` TEXT NOT NULL,
                    `quantity` REAL NOT NULL,
                    `unitPriceCents` INTEGER NOT NULL,
                    `unitCostCents` INTEGER NOT NULL,
                    `lineTotalCents` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_items_businessId` ON `transaction_items` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_items_ledgerEntryId` ON `transaction_items` (`ledgerEntryId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `business_activities` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `actorUserId` TEXT,
                    `category` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `referenceId` TEXT,
                    `occurredAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_business_activities_businessId` ON `business_activities` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_business_activities_occurredAtEpochMs` ON `business_activities` (`occurredAtEpochMs`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `insights` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `periodKey` TEXT NOT NULL,
                    `kind` TEXT NOT NULL,
                    `headline` TEXT NOT NULL,
                    `summary` TEXT NOT NULL,
                    `confidenceLabel` TEXT NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_insights_businessId` ON `insights` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_insights_periodKey` ON `insights` (`periodKey`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `opportunities` (
                    `id` TEXT NOT NULL,
                    `businessId` TEXT NOT NULL,
                    `kind` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `providerName` TEXT,
                    `status` TEXT NOT NULL,
                    `expiresAtEpochMs` INTEGER,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`businessId`) REFERENCES `businesses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_opportunities_businessId` ON `opportunities` (`businessId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_opportunities_status` ON `opportunities` (`status`)")
        }
    }

    // Must stay below every migration above: Kotlin initialises properties in order.
    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
}
