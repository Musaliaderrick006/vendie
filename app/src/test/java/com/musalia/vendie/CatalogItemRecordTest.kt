package com.musalia.vendie

import com.musalia.vendie.domain.model.CatalogItemRecord
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogItemRecordTest {
    @Test
    fun isLowStock_flagsAtOrBelowThresholdWhenActive() {
        val low = CatalogItemRecord("1", "b1", "Sugar", null, "kg", 10000, 12000, 5.0, 5.0, true, 0L)
        val ok = CatalogItemRecord("2", "b1", "Salt", null, "kg", 3000, 5000, 6.0, 5.0, true, 0L)
        val inactive = CatalogItemRecord("3", "b1", "Tea", null, "pack", 8000, 10000, 0.0, 5.0, false, 0L)

        assertTrue(low.isLowStock)
        assertFalse(ok.isLowStock)
        assertFalse(inactive.isLowStock)
    }
}