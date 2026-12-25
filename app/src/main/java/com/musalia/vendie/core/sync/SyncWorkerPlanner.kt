package com.musalia.vendie.core.sync

import java.util.concurrent.TimeUnit

data class SyncBatchSummary(
    val businessId: String,
    val attemptedCount: Int,
    val syncedCount: Int,
    val failedCount: Int,
    val skippedMaxRetriesCount: Int
)

data class SyncScheduleSpec(
    val workName: String,
    val requiresUnmeteredNetwork: Boolean,
    val initialBackoffSeconds: Long,
    val repeatIntervalHours: Long,
    val timeUnit: TimeUnit = TimeUnit.SECONDS
)

object SyncWorkerPlanner {
    fun specForBusiness(businessId: String, preferWifiOnly: Boolean = false): SyncScheduleSpec {
        val cleanId = businessId.trim()
        return SyncScheduleSpec(
            workName = "vendie_sync_$cleanId",
            requiresUnmeteredNetwork = preferWifiOnly,
            initialBackoffSeconds = SyncStatusPolicy.nextBackoffSeconds(1),
            repeatIntervalHours = 6L
        )
    }

    fun evaluateBatch(
        businessId: String,
        totalPending: Int,
        synced: Int,
        failedRetriable: Int,
        exhaustedRetries: Int
    ): SyncBatchSummary = SyncBatchSummary(
        businessId = businessId,
        attemptedCount = totalPending,
        syncedCount = synced,
        failedCount = failedRetriable,
        skippedMaxRetriesCount = exhaustedRetries
    )
}