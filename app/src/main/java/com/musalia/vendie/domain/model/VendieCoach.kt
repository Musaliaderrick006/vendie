package com.musalia.vendie.domain.model

import com.musalia.vendie.core.common.tr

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
                    title = tr("Not enough data yet"),
                    explanation = tr("Record sales and expenses in {0} to unlock deterministic business insights.", tr(periodLabel)),
                    source = tr("Ledger ({0})", tr(periodLabel)),
                    confidence = InsightConfidence.INSUFFICIENT_DATA
                )
            )
        }

        val insights = mutableListOf<CoachInsight>()

        if (summary.netCashflowCents < 0L) {
            insights += CoachInsight(
                title = tr("Negative net cashflow"),
                explanation = tr("Recorded expenses exceed recorded inflows for {0}.", tr(periodLabel)),
                source = tr("Ledger summary ({0}, {1} entries)", tr(periodLabel), summary.transactionCount),
                confidence = InsightConfidence.HIGH
            )
        } else {
            insights += CoachInsight(
                title = tr("Positive net cashflow"),
                explanation = tr("Recorded sales and repayments exceed recorded expenses for {0}.", tr(periodLabel)),
                source = tr("Ledger summary ({0}, {1} entries)", tr(periodLabel), summary.transactionCount),
                confidence = InsightConfidence.HIGH
            )
        }

        if (summary.openCreditCents > 0L) {
            insights += CoachInsight(
                title = tr("Unpaid customer credit"),
                explanation = tr("Open Madeni balances remain outstanding and reduce available cash ({0}).", currencyCode),
                source = tr("Credit accounts ({0})", tr(periodLabel)),
                confidence = InsightConfidence.HIGH
            )
        }

        if (summary.lowStockCount > 0) {
            insights += CoachInsight(
                title = tr("Low-stock alert"),
                explanation = tr("{0} active catalog item(s) are at or below their low-stock threshold.", summary.lowStockCount),
                source = tr("Catalog inventory"),
                confidence = InsightConfidence.HIGH
            )
        }

        return insights
    }
}