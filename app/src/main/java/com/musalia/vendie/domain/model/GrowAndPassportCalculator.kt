package com.musalia.vendie.domain.model

data class GrowProfitabilitySummary(
    val revenueCents: Long,
    val expenseCents: Long,
    val netCents: Long,
    val marginPercent: Double,
    val entryCount: Int,
    val hasSufficientHistory: Boolean
)

data class PassportLayerStatus(
    val identityVerified: Boolean,
    val activityVerified: Boolean,
    val performanceSummaryLabel: String,
    val sharedSectionsCount: Int
)

object GrowAndPassportCalculator {
    fun computeProfitability(entries: List<LedgerEntryRecord>): GrowProfitabilitySummary {
        val revenue = entries
            .filter { it.type == LedgerEntryType.SALE || it.type == LedgerEntryType.CREDIT_PAYMENT }
            .sumOf { it.amountCents }
        val expense = entries
            .filter { it.type == LedgerEntryType.EXPENSE }
            .sumOf { it.amountCents }
        val net = revenue - expense
        val margin = if (revenue > 0L) (net.toDouble() / revenue.toDouble()) * 100.0 else 0.0
        return GrowProfitabilitySummary(
            revenueCents = revenue,
            expenseCents = expense,
            netCents = net,
            marginPercent = margin,
            entryCount = entries.size,
            hasSufficientHistory = entries.size >= 3
        )
    }

    fun buildPassportStatus(
        hasVerifiedOwner: Boolean,
        completedWorkCount: Int,
        ledgerEntryCount: Int,
        shareLocation: Boolean,
        shareOperatingHistory: Boolean,
        sharePerformanceIndicators: Boolean,
        shareContactDetails: Boolean
    ): PassportLayerStatus {
        val sharedCount = listOf(
            shareLocation,
            shareOperatingHistory,
            sharePerformanceIndicators,
            shareContactDetails
        ).count { it }

        val perfLabel = if (!sharePerformanceIndicators) {
            "Private (consent required)"
        } else if (ledgerEntryCount == 0 && completedWorkCount == 0) {
            "No recorded activity yet"
        } else {
            "$ledgerEntryCount ledger entries, $completedWorkCount completed work items"
        }

        return PassportLayerStatus(
            identityVerified = hasVerifiedOwner,
            activityVerified = completedWorkCount > 0 || ledgerEntryCount >= 5,
            performanceSummaryLabel = perfLabel,
            sharedSectionsCount = sharedCount
        )
    }
}