package com.musalia.vendie.core.navigation

import com.musalia.vendie.feature.insights.ReportingPeriod
import com.musalia.vendie.feature.passport.PassportUiState

data class VendieHubBundleState(
    val hubState: VendieSubHubState = VendieSubHubState(),
    val selectedPeriod: ReportingPeriod = ReportingPeriod.THIS_MONTH,
    val passportState: PassportUiState,
    val lastExportSummary: String? = null
)

object VendieHubStateCoordinator {
    fun openRoute(state: VendieHubBundleState, route: VendieSubRoute): VendieHubBundleState =
        state.copy(hubState = state.hubState.open(route))

    fun goBack(state: VendieHubBundleState): VendieHubBundleState =
        state.copy(hubState = state.hubState.goBack())

    fun selectPeriod(state: VendieHubBundleState, period: ReportingPeriod): VendieHubBundleState =
        state.copy(selectedPeriod = period)

    fun recordExportSummary(state: VendieHubBundleState, summary: String): VendieHubBundleState =
        state.copy(lastExportSummary = summary)

    fun clearExportSummary(state: VendieHubBundleState): VendieHubBundleState =
        state.copy(lastExportSummary = null)

    fun updatePassportConsent(
        state: VendieHubBundleState,
        shareLocation: Boolean = state.passportState.passport.consent.shareLocation,
        shareOperatingHistory: Boolean = state.passportState.passport.consent.shareOperatingHistory,
        sharePerformanceIndicators: Boolean = state.passportState.passport.consent.sharePerformanceIndicators,
        shareContactDetails: Boolean = state.passportState.passport.consent.shareContactDetails
    ): VendieHubBundleState = state.copy(
        passportState = SubHubIntegrationHelper.togglePassportConsent(
            state = state.passportState,
            shareLocation = shareLocation,
            shareOperatingHistory = shareOperatingHistory,
            sharePerformanceIndicators = sharePerformanceIndicators,
            shareContactDetails = shareContactDetails
        )
    )
}