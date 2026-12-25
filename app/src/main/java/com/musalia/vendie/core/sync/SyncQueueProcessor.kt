package com.musalia.vendie.core.sync

import com.musalia.vendie.domain.model.SyncOperationRecord
import com.musalia.vendie.domain.repository.SyncQueueRepository

fun interface SyncTransport {
    suspend fun push(operation: SyncOperationRecord): Result<Unit>
}

class SyncQueueProcessor(
    private val queueRepository: SyncQueueRepository,
    private val transport: SyncTransport
) {
    suspend fun drainBusinessQueue(businessId: String): SyncBatchSummary {
        val pending = queueRepository.getPendingOperations(businessId)
        var synced = 0
        var failedRetriable = 0
        var exhausted = 0

        for (op in pending) {
            if (!SyncStatusPolicy.canRetry(op.retryCount)) {
                exhausted++
                continue
            }
            val result = transport.push(op)
            if (result.isSuccess) {
                queueRepository.markSynced(op.id)
                synced++
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Sync failed"
                queueRepository.markFailed(op.id, op.retryCount, msg)
                if (SyncStatusPolicy.canRetry(op.retryCount + 1)) {
                    failedRetriable++
                } else {
                    exhausted++
                }
            }
        }

        return SyncWorkerPlanner.evaluateBatch(
            businessId = businessId,
            totalPending = pending.size,
            synced = synced,
            failedRetriable = failedRetriable,
            exhaustedRetries = exhausted
        )
    }
}