package com.musalia.vendie.core.sync

import kotlin.math.min
import kotlin.math.pow

object SyncStatusPolicy {
    const val MAX_RETRIES = 5
    private const val BASE_DELAY_SECONDS = 30.0
    private const val MAX_DELAY_SECONDS = 3600L

    fun canRetry(retryCount: Int): Boolean = retryCount < MAX_RETRIES

    fun nextBackoffSeconds(retryCount: Int): Long {
        if (retryCount <= 0) return BASE_DELAY_SECONDS.toLong()
        val computed = (BASE_DELAY_SECONDS * 2.0.pow((retryCount - 1).coerceAtMost(8))).toLong()
        return min(computed, MAX_DELAY_SECONDS)
    }

    fun buildIdempotencyKey(businessId: String, operationType: String, recordId: String): String {
        return "${businessId.trim()}:${operationType.trim().uppercase()}:${recordId.trim()}"
    }
}