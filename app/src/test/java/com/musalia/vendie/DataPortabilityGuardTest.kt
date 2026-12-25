package com.musalia.vendie

import com.musalia.vendie.domain.model.DataPortabilityGuard
import org.junit.Assert.assertTrue
import org.junit.Test

class DataPortabilityGuardTest {
    @Test
    fun validateDeletionConfirmation_requiresExactBusinessNameMatch() {
        assertTrue(DataPortabilityGuard.validateDeletionConfirmation("Kahawa Kiosk", "Kahawa Kiosk").isSuccess)
        assertTrue(DataPortabilityGuard.validateDeletionConfirmation("Kahawa Kiosk", "kahawa kiosk").isFailure)
        assertTrue(DataPortabilityGuard.validateDeletionConfirmation("Kahawa Kiosk", "").isFailure)
    }
}