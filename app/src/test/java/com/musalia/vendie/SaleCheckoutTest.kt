package com.musalia.vendie

import com.musalia.vendie.domain.model.MoneyText
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.SaleCheckout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaleCheckoutTest {
    @Test
    fun splitAndPartPaymentLeavesBalanceAsCredit() {
        val legs = SaleCheckout.legs(100_000L, 30_000L, 40_000L, 0L).getOrThrow()
        assertEquals(listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY, PaymentMethod.CREDIT), legs.map { it.method })
        assertEquals(30_000L, legs.last().amountCents)
    }

    @Test
    fun extraCashIsChangeNotIncome() {
        val legs = SaleCheckout.legs(100_000L, 150_000L, 0L, 0L).getOrThrow()
        assertEquals(100_000L, legs.sumOf { it.amountCents })
    }

    @Test
    fun electronicOverpaymentIsRejected() {
        assertTrue(SaleCheckout.legs(100_000L, 0L, 120_000L, 0L).isFailure)
    }

    @Test
    fun moneyTextParsesAndFormats() {
        assertEquals(100_050L, MoneyText.parseCents("1,000.50"))
        assertNull(MoneyText.parseCents("-1"))
        assertEquals("KES 1,000.50", MoneyText.format(100_050L, "KES"))
    }
}
