package com.musalia.vendie.domain.model

data class ExportManifest(
    val businessId: String,
    val currencyCode: String,
    val generatedAtEpochMs: Long,
    val ledgerRowCount: Int,
    val customerCount: Int,
    val supplierCount: Int,
    val pendingSyncCount: Int,
    val schemaVersion: Int = 7
)

object DataPortabilityGuard {
    fun validateDeletionConfirmation(businessName: String, typedConfirmation: String): Result<Unit> {
        val expected = businessName.trim()
        val actual = typedConfirmation.trim()
        if (expected.isEmpty() || actual != expected) {
            return Result.failure(
                IllegalArgumentException("Type the exact business name to confirm deletion.")
            )
        }
        return Result.success(Unit)
    }
}