package com.musalia.vendie.data.repository

import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.core.sync.SyncStatusPolicy
import com.musalia.vendie.data.local.dao.SyncDao
import com.musalia.vendie.data.local.entity.AuditEventEntity
import com.musalia.vendie.data.local.entity.SyncOperationEntity
import com.musalia.vendie.domain.model.AuditEventRecord
import com.musalia.vendie.domain.model.SyncOperationRecord
import com.musalia.vendie.domain.model.SyncStatus
import com.musalia.vendie.domain.repository.SyncQueueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalSyncQueueRepository(
    private val syncDao: SyncDao
) : SyncQueueRepository {

    override fun observePendingCount(businessId: String): Flow<Int> =
        syncDao.observePendingCount(businessId)

    override fun observeAuditEvents(businessId: String): Flow<List<AuditEventRecord>> =
        syncDao.observeAuditEvents(businessId).map { list ->
            list.map {
                AuditEventRecord(it.id, it.businessId, it.userId, it.action, it.recordRef, it.details, it.createdAtEpochMs)
            }
        }

    override suspend fun enqueueOperation(businessId: String, operationType: String, recordId: String) {
        val now = System.currentTimeMillis()
        val key = SyncStatusPolicy.buildIdempotencyKey(businessId, operationType, recordId)
        syncDao.enqueue(
            SyncOperationEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                operationType = operationType.trim().uppercase(),
                recordId = recordId,
                idempotencyKey = key,
                status = SyncStatus.PENDING.name,
                retryCount = 0,
                lastError = null,
                createdAtEpochMs = now,
                updatedAtEpochMs = now
            )
        )
    }

    override suspend fun getPendingOperations(businessId: String): List<SyncOperationRecord> =
        syncDao.pendingOperations(businessId).map {
            SyncOperationRecord(
                id = it.id,
                businessId = it.businessId,
                operationType = it.operationType,
                recordId = it.recordId,
                idempotencyKey = it.idempotencyKey,
                status = runCatching { SyncStatus.valueOf(it.status) }.getOrDefault(SyncStatus.PENDING),
                retryCount = it.retryCount,
                lastError = it.lastError,
                createdAtEpochMs = it.createdAtEpochMs,
                updatedAtEpochMs = it.updatedAtEpochMs
            )
        }

    override suspend fun markSynced(operationId: String) {
        syncDao.updateStatus(operationId, SyncStatus.SYNCED.name, 0, null, System.currentTimeMillis())
    }

    override suspend fun markFailed(operationId: String, currentRetryCount: Int, errorMessage: String) {
        syncDao.updateStatus(
            id = operationId,
            status = SyncStatus.FAILED.name,
            retryCount = currentRetryCount + 1,
            lastError = errorMessage.take(240),
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun logAuditEvent(
        businessId: String,
        userId: String?,
        action: String,
        recordRef: String?,
        details: String?
    ) {
        syncDao.insertAuditEvent(
            AuditEventEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                userId = userId,
                action = action.trim().uppercase(),
                recordRef = recordRef,
                details = details?.trim()?.ifBlank { null },
                createdAtEpochMs = System.currentTimeMillis()
            )
        )
    }
}