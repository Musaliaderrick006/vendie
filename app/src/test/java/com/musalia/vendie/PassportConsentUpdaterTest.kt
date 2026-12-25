package com.musalia.vendie

import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.domain.model.VerificationState
import com.musalia.vendie.feature.passport.PassportConsentUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PassportConsentUpdaterTest {
    @Test
    fun update_changesOnlyRequestedFlagAndPreservesVerification() {
        val initial = BusinessPassportRecord(
            businessId = "biz-1",
            displayName = "Kahawa Kiosk",
            category = "Retail",
            identityVerification = VerificationState.PENDING,
            activityVerification = VerificationState.UNVERIFIED,
            updatedAtEpochMs = 1L
        )
        val updated = PassportConsentUpdater.update(initial, shareLocation = true)
        assertTrue(updated.consent.shareLocation)
        assertFalse(updated.consent.shareOperatingHistory)
        assertFalse(updated.consent.sharePerformanceIndicators)
        assertEquals(VerificationState.PENDING, updated.identityVerification)
        assertEquals(VerificationState.UNVERIFIED, updated.activityVerification)
    }
}