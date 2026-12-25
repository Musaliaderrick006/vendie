package com.musalia.vendie

import com.musalia.vendie.domain.model.CreditAgingBucket
import com.musalia.vendie.domain.model.CreditAgingCalculator
import com.musalia.vendie.domain.model.CreditReceivableSnapshot
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.ReceiptTextFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreditAndReceiptTest {
    @Test
    fun creditAgingCalculator_groupsBalancesByAge() {
        val dayMs = 24L * 60L * 60L * 1000L
        val now = 40L * dayMs
        val summary = CreditAgingCalculator.summarize(
            listOf(
                CreditReceivableSnapshot("1", "Amina", 5000L, now - (2L * dayMs)),
                CreditReceivableSnapshot("2", "Brian", 8000L, now - (35L * dayMs)),
                CreditReceivableSnapshot("3", "Cleared", 0L, now - (10L * dayMs))
            ),
            nowEpochMs = now
        )
        assertEquals(13000L, summary.totalOpenCents)
        assertEquals(5000L, summary.byBucketCents[CreditAgingBucket.DUE_7_DAYS])
        assertEquals(8000L, summary.byBucketCents[CreditAgingBucket.OVERDUE_30_PLUS])
    }

    @Test
    fun receiptTextFormatter_formatsShareableSummary() {
        val entry = LedgerEntryRecord(
            id = "abcdef1234",
            businessId = "b1",
            type = LedgerEntryType.SALE,
            paymentMethod = PaymentMethod.MOBILE_MONEY,
            amountCents = 150000L,
            catalogItemId = null,
            quantity = null,
            customerName = "Amina",
            note = "2x Unga",
            createdAtEpochMs = 1L
        )
        val text = ReceiptTextFormatter.format("Kahawa Kiosk", "kes", entry)
        assertTrue(text.contains("Kahawa Kiosk"))
        assertTrue(text.contains("Receipt #ABCDEF12"))
        assertTrue(text.contains("KES 1,500.00"))
        assertTrue(text.contains("Customer: Amina"))
    }
}