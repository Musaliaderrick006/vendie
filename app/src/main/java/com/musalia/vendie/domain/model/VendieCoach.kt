package com.musalia.vendie.domain.model

enum class InsightConfidence { HIGH, MEDIUM, INSUFFICIENT_DATA }

data class CoachInsight(
    val title: String,
    val explanation: String,
    val source: String,
    val confidence: InsightConfidence
)

object VendieCoach {
    fun analyze(summary: BusinessSummary, currencyCode: String, periodLabel: String): List<CoachInsight> {
        if (summary.transactionCount == 0) {
            return listOf(
                CoachInsight(
                    title = "Not enough data yet",
                    explanation = "Record sales and expenses in $periodLabel to unlock deterministic business insights.",
                    source = "Ledger ($periodLabel)",
                    confidence = InsightConfidence.INSUFFICIENT_DATA
                )
            )
        }

        val insights = mutableListOf<CoachInsight>()

        if (summary.netCashflowCents < 0L) {
            insights += CoachInsight(
                title = "Negative net cashflow",
                explanation = "Recorded expenses exceed recorded inflows for $periodLabel.",
                source = "Ledger summary ($periodLabel, ${summary.transactionCount} entries)",
                confidence = InsightConfidence.HIGH
            )
        } else {
            insights += CoachInsight(
                title = "Positive net cashflow",
                explanation = "Recorded sales and repayments exceed recorded expenses for $periodLabel.",
                source = "Ledger summary ($periodLabel, ${summary.transactionCount} entries)",
                confidence = InsightConfidence.HIGH
            )
        }

        if (summary.openCreditCents > 0L) {
            insights += CoachInsight(
                title = "Unpaid customer credit",
                explanation = "Open Madeni balances remain outstanding and reduce available cash ($currencyCode).",
                source = "Credit accounts ($periodLabel)",
                confidence = InsightConfidence.HIGH
            )
        }

        if (summary.lowStockCount > 0) {
            insights += CoachInsight(
                title = "Low-stock alert",
                explanation = "${summary.lowStockCount} active catalog item(s) are at or below their low-stock threshold.",
                source = "Catalog inventory",
                confidence = InsightConfidence.HIGH
            )
        }

        return insights
    }
}