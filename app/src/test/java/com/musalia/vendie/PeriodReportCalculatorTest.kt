package com.musalia.vendie

import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.PeriodReportCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodReportCalculatorTest {
    @Test
    fun summarizeRange_filtersByTimestampAndComputesNetCashflow() {
        val entries = listOf(
            LedgerEntryRecord("1", "b1", LedgerEntryType.SALE, PaymentMethod.CASH, 10000L, null, null, null, null, 1000L),
            LedgerEntryRecord("2", "b1", LedgerEntryType.EXPENSE, PaymentMethod.CASH, 3000L, null, null, null, null, 1500L),
            LedgerEntryRecord("3", "b1", LedgerEntryType.SALE, PaymentMethod.MOBILE_MONEY, 99999L, null, null, null, null, 5000L)
        )
        val summary = PeriodReportCalculator.summarizeRange(entries, 1000L, 2000L, "Today")
        assertEquals(2, summary.entryCount)
        assertEquals(10000L, summary.salesCents)
        assertEquals(3000L, summary.expensesCents)
        assertEquals(7000L, summary.netCashflowCents)
    }
}