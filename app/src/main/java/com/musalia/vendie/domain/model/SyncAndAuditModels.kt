package com.musalia.vendie.domain.model

enum class SyncStatus { PENDING, IN_FLIGHT, SYNCED, FAILED }

data class SyncOperationRecord(
    val id: String,
    val businessId: String,
    val operationType: String,
    val recordId: String,
    val idempotencyKey: String,
    val status: SyncStatus,
    val retryCount: Int,
    val lastError: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

data class AuditEventRecord(
    val id: String,
    val businessId: String,
    val userId: String?,
    val action: String,
    val recordRef: String?,
    val details: String?,
    val createdAtEpochMs: Long
)