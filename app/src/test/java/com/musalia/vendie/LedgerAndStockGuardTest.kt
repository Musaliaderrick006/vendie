package com.musalia.vendie

import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.LedgerEntryValidator
import com.musalia.vendie.domain.model.LowStockAlertEvaluator
import com.musalia.vendie.domain.model.StockThresholdSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerAndStockGuardTest {
    @Test
    fun ledgerEntryValidator_blocksInvalidAmountsAndMissingRepaymentCustomer() {
        assertTrue(LedgerEntryValidator.validate(LedgerEntryType.SALE, 5000L, 1.0, null).isSuccess)
        assertTrue(LedgerEntryValidator.validate(LedgerEntryType.SALE, 0L, 1.0, null).isFailure)
        assertTrue(LedgerEntryValidator.validate(LedgerEntryType.SALE, 5000L, -2.0, null).isFailure)
        assertTrue(LedgerEntryValidator.validate(LedgerEntryType.CREDIT_PAYMENT, 2000L, null, " ").isFailure)
        assertTrue(LedgerEntryValidator.validate(LedgerEntryType.CREDIT_PAYMENT, 2000L, null, "Amina").isSuccess)
    }

    @Test
    fun lowStockAlertEvaluator_flagsAndSortsByLargestDeficit() {
        val alerts = LowStockAlertEvaluator.findAlerts(
            listOf(
                StockThresholdSnapshot("1", "Sugar 1kg", 10.0, 5.0),
                StockThresholdSnapshot("2", "Cooking Oil", 1.0, 6.0),
                StockThresholdSnapshot("3", "Unga 2kg", 3.0, 5.0)
            )
        )
        assertEquals(2, alerts.size)
        assertEquals("2", alerts[0].itemId)
        assertEquals(5.0, alerts[0].deficit, 0.001)
        assertEquals("3", alerts[1].itemId)
    }
}