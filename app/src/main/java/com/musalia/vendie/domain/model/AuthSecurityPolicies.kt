package com.musalia.vendie.domain.model

data class PasswordResetRequest(
    val identifier: String,
    val recoveryCode: String,
    val newPassword: String
)

data class DataDeletionPlan(
    val businessId: String,
    val exportedBackupFirst: Boolean,
    val confirmedByOwner: Boolean,
    val auditAction: String = "BUSINESS_DATA_DELETION_REQUESTED"
)

object AuthSecurityPolicies {
    fun validatePasswordReset(request: PasswordResetRequest): Result<Unit> {
        if (request.identifier.isBlank()) {
            return Result.failure(IllegalArgumentException("Account identifier is required."))
        }
        if (request.recoveryCode.trim().length < 6) {
            return Result.failure(IllegalArgumentException("Recovery code must be at least 6 characters."))
        }
        if (request.newPassword.length < 8) {
            return Result.failure(IllegalArgumentException("New password must be at least 8 characters."))
        }
        return Result.success(Unit)
    }

    fun validateDeletionPlan(plan: DataDeletionPlan): Result<DataDeletionPlan> {
        if (plan.businessId.isBlank()) {
            return Result.failure(IllegalArgumentException("Business ID is required."))
        }
        if (!plan.exportedBackupFirst) {
            return Result.failure(IllegalArgumentException("Export a backup before deleting business records."))
        }
        if (!plan.confirmedByOwner) {
            return Result.failure(IllegalArgumentException("Owner confirmation is required to delete business data."))
        }
        return Result.success(plan)
    }
}