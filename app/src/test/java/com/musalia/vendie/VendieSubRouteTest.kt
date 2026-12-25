package com.musalia.vendie

import com.musalia.vendie.core.navigation.VendieSubRoute
import org.junit.Assert.assertEquals
import org.junit.Test

class VendieSubRouteTest {
    @Test
    fun allSubRoutes_haveUniqueRouteIds() {
        val routes = VendieSubRoute.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }
}