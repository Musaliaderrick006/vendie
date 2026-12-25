package com.musalia.vendie.feature.insights

import com.musalia.vendie.domain.model.BusinessSummary
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.PeriodReportCalculator
import com.musalia.vendie.domain.model.VendieCoach

object CoachStateBuilder {
    fun build(
        entries: List<LedgerEntryRecord>,
        selectedPeriod: ReportingPeriod,
        openCreditCents: Long,
        lowStockCount: Int,
        activeItemCount: Int,
        currencyCode: String,
        pendingSyncCount: Int,
        nowEpochMs: Long = System.currentTimeMillis()
    ): CoachUiState {
        val startMs = (nowEpochMs - selectedPeriod.windowMs).coerceAtLeast(0L)
        val periodSummary = PeriodReportCalculator.summarizeRange(
            entries = entries,
            startInclusiveEpochMs = startMs,
            endInclusiveEpochMs = nowEpochMs,
            label = selectedPeriod.label
        )
        val businessSummary = BusinessSummary(
            totalSalesCents = periodSummary.salesCents,
            totalExpensesCents = periodSummary.expensesCents,
            totalCreditRepaidCents = periodSummary.repaymentsCents,
            netCashflowCents = periodSummary.netCashflowCents,
            openCreditCents = openCreditCents,
            activeItemCount = activeItemCount,
            lowStockCount = lowStockCount,
            inventoryCostValueCents = 0L,
            inventoryRetailValueCents = 0L,
            transactionCount = periodSummary.entryCount,
            paymentBreakdownCents = emptyMap()
        )
        val insights = VendieCoach.analyze(
            summary = businessSummary,
            currencyCode = currencyCode,
            periodLabel = selectedPeriod.label
        )
        return CoachUiState(
            currencyCode = currencyCode,
            selectedPeriod = selectedPeriod,
            periodSummary = periodSummary,
            insights = insights,
            pendingSyncCount = pendingSyncCount
        )
    }
}