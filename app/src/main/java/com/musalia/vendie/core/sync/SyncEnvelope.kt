package com.musalia.vendie.core.sync

import com.musalia.vendie.domain.model.SyncOperationRecord

data class SyncEnvelope(
    val idempotencyKey: String,
    val businessId: String,
    val operationType: String,
    val recordId: String,
    val retryCount: Int
)

object SyncEnvelopeMapper {
    fun fromRecord(record: SyncOperationRecord): SyncEnvelope = SyncEnvelope(
        idempotencyKey = record.idempotencyKey.ifBlank {
            SyncStatusPolicy.buildIdempotencyKey(record.businessId, record.operationType, record.recordId)
        },
        businessId = record.businessId.trim(),
        operationType = record.operationType.trim().uppercase(),
        recordId = record.recordId.trim(),
        retryCount = record.retryCount.coerceAtLeast(0)
    )
}