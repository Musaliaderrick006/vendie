package com.musalia.vendie.feature.passport

import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.domain.model.PassportVisibilityConsent

data class PassportUiState(
    val passport: BusinessPassportRecord,
    val statusMessage: String? = null
)

object PassportConsentUpdater {
    fun update(
        current: BusinessPassportRecord,
        shareLocation: Boolean = current.consent.shareLocation,
        shareOperatingHistory: Boolean = current.consent.shareOperatingHistory,
        sharePerformanceIndicators: Boolean = current.consent.sharePerformanceIndicators,
        shareContactDetails: Boolean = current.consent.shareContactDetails
    ): BusinessPassportRecord = current.copy(
        consent = PassportVisibilityConsent(
            shareLocation = shareLocation,
            shareOperatingHistory = shareOperatingHistory,
            sharePerformanceIndicators = sharePerformanceIndicators,
            shareContactDetails = shareContactDetails
        )
    )
}