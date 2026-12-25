package com.musalia.vendie

import com.musalia.vendie.domain.model.BusinessAnalytics
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.CreditAccountRecord
import com.musalia.vendie.domain.model.CreditStatus
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessAnalyticsTest {
    @Test
    fun compute_calculatesNetCashflowOpenCreditAndInventoryValues() {
        val items = listOf(
            CatalogItemRecord("i1", "b1", "Sugar", null, "kg", 10000L, 14000L, 3.0, 5.0, true, 0L)
        )
        val entries = listOf(
            LedgerEntryRecord("e1", "b1", LedgerEntryType.SALE, PaymentMethod.CASH, 20000L, null, null, null, null, 1L),
            LedgerEntryRecord("e2", "b1", LedgerEntryType.SALE, PaymentMethod.CREDIT, 10000L, null, null, "Amina", null, 2L),
            LedgerEntryRecord("e3", "b1", LedgerEntryType.CREDIT_PAYMENT, PaymentMethod.MOBILE_MONEY, 4000L, null, null, "Amina", null, 3L),
            LedgerEntryRecord("e4", "b1", LedgerEntryType.EXPENSE, PaymentMethod.CASH, 5000L, null, null, null, "Bags", 4L)
        )
        val credits = listOf(
            CreditAccountRecord("c1", "b1", "Amina", null, 10000L, 6000L, CreditStatus.PARTIAL, 3L)
        )

        val summary = BusinessAnalytics.compute(items, entries, credits)
        assertEquals(30000L, summary.totalSalesCents)
        assertEquals(19000L, summary.netCashflowCents) // (20000 + 4000) - 5000
        assertEquals(6000L, summary.openCreditCents)
        assertEquals(30000L, summary.inventoryCostValueCents)
        assertEquals(42000L, summary.inventoryRetailValueCents)
        assertEquals(1, summary.lowStockCount)

        val csv = BusinessAnalytics.toCsvReport("Kiosk A", "KES", entries)
        assertTrue(csv.contains("Kiosk A (KES)"))
        assertTrue(csv.contains("MOBILE_MONEY"))
    }
}