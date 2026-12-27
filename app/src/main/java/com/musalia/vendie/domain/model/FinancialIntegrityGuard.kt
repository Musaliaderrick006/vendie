package com.musalia.vendie.domain.model

data class FinancialLedgerSnapshot(
    val cashReceivedCents: Long,
    val salesRevenueCents: Long,
    val expensesCents: Long,
    val cogsCents: Long,
    val ledgerEntryCount: Int,
    val distinctDaysCount: Int
) {
    val estimatedGrossProfitCents: Long
        get() = salesRevenueCents - cogsCents

    val netOperatingMarginCents: Long
        get() = salesRevenueCents - expensesCents

    val hasSufficientInsightData: Boolean
        get() = ledgerEntryCount >= MIN_ENTRIES_FOR_INSIGHTS && distinctDaysCount >= MIN_DAYS_FOR_INSIGHTS

    companion object {
        const val MIN_ENTRIES_FOR_INSIGHTS = 5
        const val MIN_DAYS_FOR_INSIGHTS = 3
    }
}

object FinancialIntegrityGuard {
    fun validateReversal(originalEntryId: String, reason: String): Result<Unit> {
        if (originalEntryId.isBlank()) {
            return Result.failure(IllegalArgumentException("Reversal must reference an original ledger entry."))
        }
        if (reason.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Provide a clear reason for adjusting or reversing a record."))
        }
        return Result.success(Unit)
    }

    fun insightConfidenceLabel(snapshot: FinancialLedgerSnapshot): String =
        if (snapshot.hasSufficientInsightData) {
            "Deterministic (${snapshot.ledgerEntryCount} entries, ${snapshot.distinctDaysCount} days)"
        } else {
            "Insufficient data (need >= ${FinancialLedgerSnapshot.MIN_ENTRIES_FOR_INSIGHTS} entries across >= ${FinancialLedgerSnapshot.MIN_DAYS_FOR_INSIGHTS} days)"
        }
}