package com.musalia.vendie

import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.domain.model.IndustryPackType
import com.musalia.vendie.domain.model.VerificationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndustryAndPassportTest {
    @Test
    fun industryPack_mapsCategoriesCorrectly() {
        assertEquals(IndustryPackType.SALON_PERSONAL_CARE, IndustryPackType.fromCategory("Salon & Beauty"))
        assertFalse(IndustryPackType.SALON_PERSONAL_CARE.supportsStockTracking)
        assertTrue(IndustryPackType.SALON_PERSONAL_CARE.supportsAppointmentsOrJobs)
        assertEquals(IndustryPackType.FOOD_PRODUCE, IndustryPackType.fromCategory("Fresh produce vendor"))
        assertTrue(IndustryPackType.FOOD_PRODUCE.supportsWastageTracking)
    }

    @Test
    fun businessPassport_defaultsToPrivateAndUnverified() {
        val passport = BusinessPassportRecord(
            businessId = "biz-1",
            displayName = "Test Kiosk",
            category = "Retail",
            updatedAtEpochMs = 1L
        )
        assertEquals(VerificationState.UNVERIFIED, passport.identityVerification)
        assertEquals(VerificationState.UNVERIFIED, passport.activityVerification)
        assertFalse(passport.consent.shareLocation)
        assertFalse(passport.consent.sharePerformanceIndicators)
    }
}