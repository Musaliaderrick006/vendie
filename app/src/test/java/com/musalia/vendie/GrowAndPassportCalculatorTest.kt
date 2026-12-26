package com.musalia.vendie

import com.musalia.vendie.domain.model.GrowAndPassportCalculator
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GrowAndPassportCalculatorTest {
    private fun entry(id: String, type: LedgerEntryType, amountCents: Long) = LedgerEntryRecord(
        id = id,
        businessId = "biz-1",
        type = type,
        amountCents = amountCents,
        paymentMethod = PaymentMethod.CASH,
        catalogItemId = null,
        quantity = null,
        customerName = null,
        note = null,
        createdAtEpochMs = 1L
    )

    @Test
    fun computesProfitabilityAndKeepsPassportLayersSeparated() {
        val summary = GrowAndPassportCalculator.computeProfitability(
            listOf(
                entry("1", LedgerEntryType.SALE, 10_000L),
                entry("2", LedgerEntryType.EXPENSE, 4_000L)
            )
        )
        assertEquals(10_000L, summary.revenueCents)
        assertEquals(4_000L, summary.expenseCents)
        assertEquals(6_000L, summary.netCents)
        assertEquals(60.0, summary.marginPercent, 0.01)
        assertFalse(summary.hasSufficientHistory)

        val hidden = GrowAndPassportCalculator.buildPassportStatus(
            hasVerifiedOwner = true,
            completedWorkCount = 2,
            ledgerEntryCount = 10,
            shareLocation = false,
            shareOperatingHistory = false,
            sharePerformanceIndicators = false,
            shareContactDetails = false
        )
        assertTrue(hidden.identityVerified)
        assertTrue(hidden.activityVerified)
        assertEquals(0, hidden.sharedSectionsCount)
        assertEquals("Private (consent required)", hidden.performanceSummaryLabel)
    }
}