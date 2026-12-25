package com.musalia.vendie.domain.model

enum class VerificationState {
    UNVERIFIED,
    PENDING,
    VERIFIED
}

data class PassportVisibilityConsent(
    val shareLocation: Boolean = false,
    val shareOperatingHistory: Boolean = false,
    val sharePerformanceIndicators: Boolean = false,
    val shareContactDetails: Boolean = false
)

data class BusinessPassportRecord(
    val businessId: String,
    val displayName: String,
    val category: String,
    val identityVerification: VerificationState = VerificationState.UNVERIFIED,
    val activityVerification: VerificationState = VerificationState.UNVERIFIED,
    val performanceIndicatorEligible: Boolean = false,
    val consent: PassportVisibilityConsent = PassportVisibilityConsent(),
    val updatedAtEpochMs: Long
)