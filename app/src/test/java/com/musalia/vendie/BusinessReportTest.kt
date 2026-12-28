package com.musalia.vendie

import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.ReportBuilder
import org.junit.Assert.assertEquals
import org.junit.Test

class BusinessReportTest {
    @Test
    fun creditIsNotCashAndProfitSubtractsCost() {
        val items = listOf(CatalogItemRecord("i1", "b1", "Sugar", null, "kg", 10000L, 14000L, 3.0, 5.0, true, 0L))
        val entries = listOf(
            LedgerEntryRecord("1", "b1", LedgerEntryType.SALE, PaymentMethod.CASH, 20000L, "i1", 2.0, null, null, 10L),
            LedgerEntryRecord("2", "b1", LedgerEntryType.SALE, PaymentMethod.CREDIT, 8000L, "i1", null, "Amina", null, 10L),
            LedgerEntryRecord("3", "b1", LedgerEntryType.EXPENSE, PaymentMethod.CASH, 3000L, null, null, null, null, 11L)
        )
        val report = ReportBuilder.build(entries, items, 0L, 100L)
        assertEquals(28000L, report.salesCents)
        assertEquals(20000L, report.cashReceivedCents)
        assertEquals(17000L, report.netCashCents)
        assertEquals(20000L, report.costOfGoodsCents)
        assertEquals(5000L, report.estimatedProfitCents)
        assertEquals(0L, report.uncostedSalesCents)
        assertEquals("Sugar", report.topItems.first().name)
    }
}
