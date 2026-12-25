package com.musalia.vendie.domain.model

data class ReleaseReadinessReport(
    val isReady: Boolean,
    val missingChecks: List<String>
)

object ReleaseChecklistValidator {
    fun evaluate(
        schemaVersion: Int,
        hasMigrationsUpToSchema: Boolean,
        hasPrivacyPolicyDoc: Boolean,
        hasTermsDoc: Boolean,
        usesFirebase: Boolean
    ): ReleaseReadinessReport {
        val checks = mutableListOf<String>()
        if (schemaVersion < 7) checks += "Room schema version must be at least 7."
        if (!hasMigrationsUpToSchema) checks += "Explicit Room migrations must cover the target schema."
        if (!hasPrivacyPolicyDoc) checks += "Privacy policy documentation is required."
        if (!hasTermsDoc) checks += "Terms of service documentation is required."
        if (usesFirebase) checks += "Firebase dependency violates Vendie free-cost policy."
        return ReleaseReadinessReport(
            isReady = checks.isEmpty(),
            missingChecks = checks
        )
    }
}