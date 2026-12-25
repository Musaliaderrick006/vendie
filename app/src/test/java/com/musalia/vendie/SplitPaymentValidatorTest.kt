package com.musalia.vendie

import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.PaymentSplitLeg
import com.musalia.vendie.domain.model.SplitPaymentValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitPaymentValidatorTest {
    @Test
    fun reconcile_returnsRemainingBalanceForPartialSplit() {
        val legs = listOf(
            PaymentSplitLeg(PaymentMethod.CASH, 60000L),
            PaymentSplitLeg(PaymentMethod.MOBILE_MONEY, 40000L)
        )
        val result = SplitPaymentValidator.reconcile(120000L, legs)
        assertTrue(result.isSuccess)
        assertEquals(20000L, result.getOrThrow())
    }

    @Test
    fun reconcile_rejectsOverpayment() {
        val legs = listOf(PaymentSplitLeg(PaymentMethod.CASH, 150000L))
        val result = SplitPaymentValidator.reconcile(100000L, legs)
        assertTrue(result.isFailure)
    }
}