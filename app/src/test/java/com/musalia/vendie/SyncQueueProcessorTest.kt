package com.musalia.vendie

import com.musalia.vendie.core.sync.SyncQueueProcessor
import com.musalia.vendie.core.sync.SyncTransport
import com.musalia.vendie.domain.model.AuditEventRecord
import com.musalia.vendie.domain.model.SyncOperationRecord
import com.musalia.vendie.domain.model.SyncStatus
import com.musalia.vendie.domain.repository.SyncQueueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncQueueProcessorTest {

    private class FakeSyncQueueRepository(
        private val pending: List<SyncOperationRecord>
    ) : SyncQueueRepository {
        val syncedIds = mutableListOf<String>()
        val failedIds = mutableListOf<String>()

        override fun observePendingCount(businessId: String): Flow<Int> = flowOf(pending.size)
        override fun observeAuditEvents(businessId: String): Flow<List<AuditEventRecord>> = flowOf(emptyList())
        override suspend fun enqueueOperation(businessId: String, operationType: String, recordId: String) = Unit
        override suspend fun getPendingOperations(businessId: String): List<SyncOperationRecord> = pending
        override suspend fun markSynced(operationId: String) { syncedIds += operationId }
        override suspend fun markFailed(operationId: String, currentRetryCount: Int, errorMessage: String) {
            failedIds += operationId
        }
        override suspend fun logAuditEvent(
            businessId: String,
            userId: String?,
            action: String,
            recordRef: String?,
            details: String?
        ) = Unit
    }

    private fun op(id: String, retries: Int = 0) = SyncOperationRecord(
        id = id,
        businessId = "biz-1",
        operationType = "SALE_RECORDED",
        recordId = "rec-$id",
        idempotencyKey = "key-$id",
        status = SyncStatus.PENDING,
        retryCount = retries,
        lastError = null,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L
    )

    @Test
    fun drainsSyncedRetriableAndExhaustedOperations() = runBlocking {
        val repo = FakeSyncQueueRepository(
            listOf(
                op("1", retries = 0),
                op("2", retries = 1),
                op("3", retries = 5)
            )
        )
        val processor = SyncQueueProcessor(
            queueRepository = repo,
            transport = SyncTransport { operation ->
                if (operation.id == "1") Result.success(Unit)
                else Result.failure(RuntimeException("Offline"))
            }
        )

        val summary = processor.drainBusinessQueue("biz-1")

        assertEquals("biz-1", summary.businessId)
        assertEquals(listOf("1"), repo.syncedIds)
        assertEquals(listOf("2"), repo.failedIds)
        assertEquals(3, summary.attemptedCount)
        assertEquals(1, summary.syncedCount)
        assertEquals(1, summary.failedCount)
        assertEquals(1, summary.skippedMaxRetriesCount)
    }
}