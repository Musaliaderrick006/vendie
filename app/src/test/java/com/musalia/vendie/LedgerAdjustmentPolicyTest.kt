package com.musalia.vendie

import com.musalia.vendie.domain.model.AdjustmentKind
import com.musalia.vendie.domain.model.LedgerAdjustmentPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerAdjustmentPolicyTest {
    @Test
    fun reversalProducesNegativeDeltaAndCorrectionComputesDifference() {
        val rev = LedgerAdjustmentPolicy.buildAdjustment(
            originalEntryId = "entry-1",
            originalAmountCents = 100_000L,
            kind = AdjustmentKind.REVERSAL,
            reason = "Duplicate entry"
        ).getOrThrow()
        assertEquals(-100_000L, rev.deltaAmountCents)

        val corr = LedgerAdjustmentPolicy.buildAdjustment(
            originalEntryId = "entry-1",
            originalAmountCents = 100_000L,
            kind = AdjustmentKind.CORRECTION,
            reason = "Price fix",
            correctedAmountCents = 85_000L
        ).getOrThrow()
        assertEquals(-15_000L, corr.deltaAmountCents)

        val invalid = LedgerAdjustmentPolicy.buildAdjustment(
            originalEntryId = "entry-1",
            originalAmountCents = 100_000L,
            kind = AdjustmentKind.REVERSAL,
            reason = "   "
        )
        assertTrue(invalid.isFailure)
    }
}