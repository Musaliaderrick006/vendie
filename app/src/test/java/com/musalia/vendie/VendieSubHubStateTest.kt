package com.musalia.vendie

import com.musalia.vendie.core.navigation.VendieSubHubState
import com.musalia.vendie.core.navigation.VendieSubRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VendieSubHubStateTest {
    @Test
    fun openAndGoBack_transitionsBetweenMoreHubAndChildRoutes() {
        val root = VendieSubHubState()
        assertFalse(root.canGoBack)
        assertEquals(VendieSubRoute.MORE_HUB, root.currentRoute)

        val coach = root.open(VendieSubRoute.COACH)
        assertTrue(coach.canGoBack)
        assertEquals(VendieSubRoute.COACH, coach.currentRoute)

        val back = coach.goBack()
        assertFalse(back.canGoBack)
        assertEquals(VendieSubRoute.MORE_HUB, back.currentRoute)
    }
}