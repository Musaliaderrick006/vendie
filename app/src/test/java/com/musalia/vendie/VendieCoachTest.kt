package com.musalia.vendie

import com.musalia.vendie.domain.model.BusinessSummary
import com.musalia.vendie.domain.model.InsightConfidence
import com.musalia.vendie.domain.model.VendieCoach
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VendieCoachTest {
    @Test
    fun analyze_returnsInsufficientDataWhenNoTransactions() {
        val summary = BusinessSummary(
            totalSalesCents = 0L,
            totalExpensesCents = 0L,
            totalCreditRepaidCents = 0L,
            netCashflowCents = 0L,
            openCreditCents = 0L,
            activeItemCount = 0,
            lowStockCount = 0,
            inventoryCostValueCents = 0L,
            inventoryRetailValueCents = 0L,
            transactionCount = 0,
            paymentBreakdownCents = emptyMap()
        )
        val insights = VendieCoach.analyze(summary, "KES", "This Month")
        assertEquals(1, insights.size)
        assertEquals(InsightConfidence.INSUFFICIENT_DATA, insights.first().confidence)
    }

    @Test
    fun analyze_flagsLowStockAndOpenCredit() {
        val summary = BusinessSummary(
            totalSalesCents = 50000L,
            totalExpensesCents = 20000L,
            totalCreditRepaidCents = 0L,
            netCashflowCents = 30000L,
            openCreditCents = 15000L,
            activeItemCount = 4,
            lowStockCount = 2,
            inventoryCostValueCents = 10000L,
            inventoryRetailValueCents = 20000L,
            transactionCount = 3,
            paymentBreakdownCents = emptyMap()
        )
        val insights = VendieCoach.analyze(summary, "KES", "This Month")
        assertTrue(insights.any { it.title == "Positive net cashflow" })
        assertTrue(insights.any { it.title == "Unpaid customer credit" })
        assertTrue(insights.any { it.title == "Low-stock alert" })
    }
}