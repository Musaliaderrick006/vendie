package com.musalia.vendie.core.security

enum class BusinessRole { OWNER, MANAGER, CASHIER, VIEWER }

object SessionGuard {
    fun canWriteLedger(role: BusinessRole): Boolean = when (role) {
        BusinessRole.OWNER, BusinessRole.MANAGER, BusinessRole.CASHIER -> true
        BusinessRole.VIEWER -> false
    }

    fun canManageTeamOrExport(role: BusinessRole): Boolean = when (role) {
        BusinessRole.OWNER, BusinessRole.MANAGER -> true
        BusinessRole.CASHIER, BusinessRole.VIEWER -> false
    }

    fun requireActiveBusiness(businessId: String?): Result<String> {
        val clean = businessId?.trim().orEmpty()
        if (clean.isEmpty()) {
            return Result.failure(IllegalStateException("No active business selected."))
        }
        return Result.success(clean)
    }
}