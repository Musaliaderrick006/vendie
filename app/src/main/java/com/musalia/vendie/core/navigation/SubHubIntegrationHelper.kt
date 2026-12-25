package com.musalia.vendie.core.navigation

import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.feature.passport.PassportConsentUpdater
import com.musalia.vendie.feature.passport.PassportUiState

object SubHubIntegrationHelper {
    fun togglePassportConsent(
        state: PassportUiState,
        shareLocation: Boolean = state.passport.consent.shareLocation,
        shareOperatingHistory: Boolean = state.passport.consent.shareOperatingHistory,
        sharePerformanceIndicators: Boolean = state.passport.consent.sharePerformanceIndicators,
        shareContactDetails: Boolean = state.passport.consent.shareContactDetails
    ): PassportUiState {
        val updated: BusinessPassportRecord = PassportConsentUpdater.update(
            current = state.passport,
            shareLocation = shareLocation,
            shareOperatingHistory = shareOperatingHistory,
            sharePerformanceIndicators = sharePerformanceIndicators,
            shareContactDetails = shareContactDetails
        )
        return state.copy(passport = updated, statusMessage = "Passport sharing preferences updated.")
    }
}