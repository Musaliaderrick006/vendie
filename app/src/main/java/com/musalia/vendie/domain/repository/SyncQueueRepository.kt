package com.musalia.vendie.domain.repository

import com.musalia.vendie.domain.model.AuditEventRecord
import com.musalia.vendie.domain.model.SyncOperationRecord
import kotlinx.coroutines.flow.Flow

interface SyncQueueRepository {
    fun observePendingCount(businessId: String): Flow<Int>
    fun observeAuditEvents(businessId: String): Flow<List<AuditEventRecord>>
    suspend fun enqueueOperation(businessId: String, operationType: String, recordId: String)
    suspend fun getPendingOperations(businessId: String): List<SyncOperationRecord>
    suspend fun markSynced(operationId: String)
    suspend fun markFailed(operationId: String, currentRetryCount: Int, errorMessage: String)
    suspend fun logAuditEvent(businessId: String, userId: String?, action: String, recordRef: String?, details: String?)
}