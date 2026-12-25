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

    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
}