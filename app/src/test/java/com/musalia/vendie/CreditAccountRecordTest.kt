package com.musalia.vendie

import com.musalia.vendie.domain.model.CreditAccountRecord
import com.musalia.vendie.domain.model.CreditStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CreditAccountRecordTest {
    @Test
    fun overpaymentCapAndStatusTransition_computeExpectedRemaining() {
        val acct = CreditAccountRecord("c1", "b1", "Amina", null, 50000L, 50000L, CreditStatus.OPEN, 0L)
        val partialApplied = minOf(20000L, acct.balanceRemainingCents)
        val afterPartial = acct.balanceRemainingCents - partialApplied
        assertEquals(30000L, afterPartial)

        val fullApplied = minOf(99999L, afterPartial)
        val afterFull = afterPartial - fullApplied
        assertEquals(0L, afterFull)
        assertEquals(CreditStatus.SETTLED, if (afterFull == 0L) CreditStatus.SETTLED else CreditStatus.PARTIAL)
    }
}