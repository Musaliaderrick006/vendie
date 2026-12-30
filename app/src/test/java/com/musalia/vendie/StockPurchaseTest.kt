package com.musalia.vendie

import com.musalia.vendie.domain.model.StockPurchase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StockPurchaseTest {
    @Test
    fun unitCost_isTotalSharedByQuantity() {
        assertEquals(3_333L, StockPurchase.unitCostCents(10_000L, 3.0))
        assertNull(StockPurchase.unitCostCents(0L, 3.0))
    }

    @Test
    fun note_keepsSupplierCostAndExtraText() {
        assertEquals("From Juma • Cost: KES 500.00 • weekly", StockPurchase.note(" Juma ", 50_000L, "KES", "weekly"))
        assertNull(StockPurchase.note("", 0L, "KES", " "))
    }
}
