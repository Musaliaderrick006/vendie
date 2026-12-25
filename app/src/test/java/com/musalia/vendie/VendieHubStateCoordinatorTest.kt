package com.musalia.vendie

import com.musalia.vendie.core.navigation.VendieHubBundleState
import com.musalia.vendie.core.navigation.VendieHubStateCoordinator
import com.musalia.vendie.core.navigation.VendieSubRoute
import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.domain.model.ReleaseChecklistValidator
import com.musalia.vendie.feature.insights.ReportingPeriod
import com.musalia.vendie.feature.passport.PassportUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VendieHubStateCoordinatorTest {
    @Test
    fun coordinator_handlesNavigationPeriodAndPassportConsent() {
        val initial = VendieHubBundleState(
            passportState = PassportUiState(
                passport = BusinessPassportRecord(
                    businessId = "biz-1",
                    displayName = "Kahawa Kiosk",
                    category = "Retail",
                    updatedAtEpochMs = 1L
                )
            )
        )
        val opened = VendieHubStateCoordinator.openRoute(initial, VendieSubRoute.COACH)
        val periodUpdated = VendieHubStateCoordinator.selectPeriod(opened, ReportingPeriod.TODAY)
        val consentUpdated = VendieHubStateCoordinator.updatePassportConsent(periodUpdated, shareLocation = true)
        val returned = VendieHubStateCoordinator.goBack(consentUpdated)

        assertEquals(ReportingPeriod.TODAY, returned.selectedPeriod)
        assertTrue(returned.passportState.passport.consent.shareLocation)
        assertFalse(returned.hubState.canGoBack)
        assertEquals(VendieSubRoute.MORE_HUB, returned.hubState.currentRoute)
    }

    @Test
    fun releaseChecklist_passesForVendieZeroCostRoomV7Baseline() {
        val report = ReleaseChecklistValidator.evaluate(
            schemaVersion = 7,
            hasMigrationsUpToSchema = true,
            hasPrivacyPolicyDoc = true,
            hasTermsDoc = true,
            usesFirebase = false
        )
        assertTrue(report.isReady)
        assertTrue(report.missingChecks.isEmpty())
    }
}