package com.musalia.vendie

import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.ReceiptTextFormatter
import org.junit.Assert.assertTrue
import org.junit.Test

class SaleReceiptTest {
    private fun leg(id: String, method: PaymentMethod, cents: Long, quantity: Double?) = LedgerEntryRecord(
        id, "b1", LedgerEntryType.SALE, method, cents, "i1", quantity, "Amina", null, 1_000L
    )

    @Test
    fun partPaidSale_showsTotalAndWhatIsStillOwed() {
        val text = ReceiptTextFormatter.formatSale(
            "Kahawa Kiosk",
            "KES",
            listOf(leg("a1", PaymentMethod.CASH, 30_000L, 2.0), leg("a2", PaymentMethod.CREDIT, 20_000L, null)),
            "Sugar"
        )
        assertTrue(text.contains("Sugar x 2"))
        assertTrue(text.contains("Total: KES 500.00"))
        assertTrue(text.contains("Not yet paid: KES 200.00"))
        assertTrue(text.contains("Customer: Amina"))
    }
}
