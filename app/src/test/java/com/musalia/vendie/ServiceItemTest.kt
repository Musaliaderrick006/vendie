package com.musalia.vendie

import com.musalia.vendie.domain.model.CatalogItemRecord
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceItemTest {
    @Test
    fun servicesNeverShowAsLowStock() {
        val haircut = CatalogItemRecord("1", "b1", "Haircut", null, "service", 0L, 30000L, 0.0, 0.0, true, 0L)
        assertTrue(haircut.isService)
        assertTrue(!haircut.isLowStock)
    }
}
