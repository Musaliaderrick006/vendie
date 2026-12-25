package com.musalia.vendie.domain.model

enum class CreditAgingBucket {
    CURRENT,
    DUE_7_DAYS,
    DUE_30_DAYS,
    OVERDUE_30_PLUS
}

data class CreditReceivableSnapshot(
    val accountId: String,
    val customerName: String,
    val balanceCents: Long,
    val createdAtEpochMs: Long
)

data class CreditAgingSummary(
    val totalOpenCents: Long,
    val byBucketCents: Map<CreditAgingBucket, Long>
)

object CreditAgingCalculator {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun bucketFor(createdAtEpochMs: Long, nowEpochMs: Long): CreditAgingBucket {
        val ageDays = ((nowEpochMs - createdAtEpochMs).coerceAtLeast(0L)) / DAY_MS
        return when {
            ageDays <= 0L -> CreditAgingBucket.CURRENT
            ageDays <= 7L -> CreditAgingBucket.DUE_7_DAYS
            ageDays <= 30L -> CreditAgingBucket.DUE_30_DAYS
            else -> CreditAgingBucket.OVERDUE_30_PLUS
        }
    }

    fun summarize(
        receivables: List<CreditReceivableSnapshot>,
        nowEpochMs: Long = System.currentTimeMillis()
    ): CreditAgingSummary {
        val open = receivables.filter { it.balanceCents > 0L }
        val grouped = open.groupBy { bucketFor(it.createdAtEpochMs, nowEpochMs) }
            .mapValues { (_, list) -> list.sumOf { it.balanceCents } }
        return CreditAgingSummary(
            totalOpenCents = open.sumOf { it.balanceCents },
            byBucketCents = grouped
        )
    }
}