package com.musalia.vendie

import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.LedgerReversal
import com.musalia.vendie.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerReversalTest {
    private fun entry(id: String, amount: Long, note: String? = null, at: Long = 5L) =
        LedgerEntryRecord(id, "b1", LedgerEntryType.SALE, PaymentMethod.CASH, amount, null, null, null, note, at)

    @Test
    fun splitSaleIsCancelledOnlyOnce() {
        val a = entry("a", 100L)
        val b = entry("b", 200L)
        assertEquals(2, LedgerReversal.group(listOf(a, b), b).size)
        assertTrue(LedgerReversal.canCancel(listOf(a, b), b))

        val reversal = entry("z", -100L, LedgerReversal.notePrefix("a") + " • mistake", at = 9L)
        assertTrue(!LedgerReversal.canCancel(listOf(a, b, reversal), a))
        assertTrue(!LedgerReversal.canCancel(listOf(a, b, reversal), b))
        assertTrue(!LedgerReversal.canCancel(listOf(a, b, reversal), reversal))
        assertEquals("Cancellation: mistake", LedgerReversal.displayNote(reversal.note))
    }
}
