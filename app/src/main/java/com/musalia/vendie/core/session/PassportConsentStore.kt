package com.musalia.vendie.core.session

import android.content.Context
import com.musalia.vendie.domain.model.PassportVisibilityConsent

/** Keeps each business's sharing choices on this phone. Everything starts switched off. */
class PassportConsentStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("vendie_passport", Context.MODE_PRIVATE)

    fun load(businessId: String) = PassportVisibilityConsent(
        shareLocation = prefs.getBoolean("$businessId.location", false),
        shareOperatingHistory = prefs.getBoolean("$businessId.history", false),
        sharePerformanceIndicators = prefs.getBoolean("$businessId.performance", false),
        shareContactDetails = prefs.getBoolean("$businessId.contact", false)
    )

    fun save(businessId: String, consent: PassportVisibilityConsent) {
        prefs.edit()
            .putBoolean("$businessId.location", consent.shareLocation)
            .putBoolean("$businessId.history", consent.shareOperatingHistory)
            .putBoolean("$businessId.performance", consent.sharePerformanceIndicators)
            .putBoolean("$businessId.contact", consent.shareContactDetails)
            .apply()
    }
}
