package com.musalia.vendie

import com.musalia.vendie.domain.model.InsightConfidence
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.feature.insights.CoachStateBuilder
import com.musalia.vendie.feature.insights.ReportingPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachStateBuilderTest {
    @Test
    fun build_returnsInsufficientDataWhenNoEntriesInRange() {
        val state = CoachStateBuilder.build(
            entries = emptyList(),
            selectedPeriod = ReportingPeriod.TODAY,
            openCreditCents = 0L,
            lowStockCount = 0,
            activeItemCount = 0,
            currencyCode = "KES",
            pendingSyncCount = 0,
            nowEpochMs = 1_000_000L
        )
        assertEquals(0, state.periodSummary.entryCount)
        assertEquals(InsightConfidence.INSUFFICIENT_DATA, state.insights.first().confidence)
    }

    @Test
    fun build_computesPeriodCashflowAndFlagsRisks() {
        val now = 100_000L
        val entries = listOf(
            LedgerEntryRecord("1", "b1", LedgerEntryType.SALE, PaymentMethod.CASH, 20000L, null, null, null, null, now - 5_000L),
            LedgerEntryRecord("2", "b1", LedgerEntryType.EXPENSE, PaymentMethod.CASH, 8000L, null, null, null, null, now - 2_000L)
        )
        val state = CoachStateBuilder.build(
            entries = entries,
            selectedPeriod = ReportingPeriod.TODAY,
            openCreditCents = 5000L,
            lowStockCount = 1,
            activeItemCount = 3,
            currencyCode = "KES",
            pendingSyncCount = 2,
            nowEpochMs = now
        )
        assertEquals(12000L, state.periodSummary.netCashflowCents)
        assertEquals(2, state.pendingSyncCount)
        assertTrue(state.insights.any { it.title == "Unpaid customer credit" })
        assertTrue(state.insights.any { it.title == "Low-stock alert" })
    }
}