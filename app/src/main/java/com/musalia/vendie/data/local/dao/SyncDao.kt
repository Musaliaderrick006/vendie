package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musalia.vendie.data.local.entity.AuditEventEntity
import com.musalia.vendie.data.local.entity.SyncOperationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueue(op: SyncOperationEntity)

    @Query("SELECT * FROM sync_operations WHERE businessId = :businessId AND status IN ('PENDING','FAILED') ORDER BY createdAtEpochMs ASC")
    suspend fun pendingOperations(businessId: String): List<SyncOperationEntity>

    @Query("SELECT COUNT(*) FROM sync_operations WHERE businessId = :businessId AND status IN ('PENDING','FAILED')")
    fun observePendingCount(businessId: String): Flow<Int>

    @Query("UPDATE sync_operations SET status = :status, retryCount = :retryCount, lastError = :lastError, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, retryCount: Int, lastError: String?, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAuditEvent(event: AuditEventEntity)

    @Query("SELECT * FROM audit_events WHERE businessId = :businessId ORDER BY createdAtEpochMs DESC LIMIT 100")
    fun observeAuditEvents(businessId: String): Flow<List<AuditEventEntity>>
}