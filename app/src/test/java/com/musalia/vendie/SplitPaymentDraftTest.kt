package com.musalia.vendie

import com.musalia.vendie.domain.model.PaymentLeg
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.SplitPaymentDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitPaymentDraftTest {
    @Test
    fun summarizesCashAndMobileMoneySplitPayment() {
        val result = SplitPaymentDraft.summarize(
            totalDueCents = 100_000L,
            legs = listOf(
                PaymentLeg(PaymentMethod.CASH, 60_000L),
                PaymentLeg(PaymentMethod.MOBILE_MONEY, 40_000L, reference = "QKL99201")
            )
        )
        assertTrue(result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals(100_000L, summary.totalPaidCents)
        assertEquals(0L, summary.remainingCents)
        assertEquals(0L, summary.changeDueCents)
        assertTrue(summary.isValid)
    }
}