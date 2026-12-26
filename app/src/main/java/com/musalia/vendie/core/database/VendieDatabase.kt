package com.musalia.vendie.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.musalia.vendie.data.local.dao.BusinessDao
import com.musalia.vendie.data.local.dao.BusinessMemberDao
import com.musalia.vendie.data.local.dao.CatalogDao
import com.musalia.vendie.data.local.dao.LedgerDao
import com.musalia.vendie.data.local.dao.RunDao
import com.musalia.vendie.data.local.dao.SyncDao
import com.musalia.vendie.data.local.dao.UserDao
import com.musalia.vendie.data.local.dao.WorkItemDao
import com.musalia.vendie.data.local.entity.AuditEventEntity
import com.musalia.vendie.data.local.entity.BusinessEntity
import com.musalia.vendie.data.local.entity.BusinessMemberEntity
import com.musalia.vendie.data.local.entity.CatalogItemEntity
import com.musalia.vendie.data.local.entity.CreditAccountEntity
import com.musalia.vendie.data.local.entity.CustomerEntity
import com.musalia.vendie.data.local.entity.LedgerEntryEntity
import com.musalia.vendie.data.local.entity.PaymentEntity
import com.musalia.vendie.data.local.entity.BusinessActivityEntity
import com.musalia.vendie.data.local.entity.BusinessProfileEntity
import com.musalia.vendie.data.local.entity.InsightEntity
import com.musalia.vendie.data.local.entity.OpportunityEntity
import com.musalia.vendie.data.local.entity.TransactionItemEntity
import com.musalia.vendie.data.local.entity.StockMovementEntity
import com.musalia.vendie.data.local.entity.SupplierEntity
import com.musalia.vendie.data.local.entity.SyncOperationEntity
import com.musalia.vendie.data.local.entity.UserEntity
import com.musalia.vendie.data.local.entity.WorkItemEntity

@Database(
    entities = [
        UserEntity::class,
        BusinessEntity::class,
        BusinessMemberEntity::class,
        CatalogItemEntity::class,
        StockMovementEntity::class,
        LedgerEntryEntity::class,
        CreditAccountEntity::class,
        CustomerEntity::class,
        SupplierEntity::class,
        PaymentEntity::class,
        BusinessProfileEntity::class,
        TransactionItemEntity::class,
        BusinessActivityEntity::class,
        InsightEntity::class,
        OpportunityEntity::class,
        SyncOperationEntity::class,
        AuditEventEntity::class,
        WorkItemEntity::class
    ],
    version = 8,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class VendieDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun businessDao(): BusinessDao
    abstract fun businessMemberDao(): BusinessMemberDao
    abstract fun catalogDao(): CatalogDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun runDao(): RunDao
    abstract fun workItemDao(): WorkItemDao
    abstract fun syncDao(): SyncDao

    companion object {
        @Volatile
        private var INSTANCE: VendieDatabase? = null

        fun getInstance(context: Context): VendieDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VendieDatabase::class.java,
                    "vendie.db"
                )
                    .addMigrations(*VendieMigrations.ALL)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}