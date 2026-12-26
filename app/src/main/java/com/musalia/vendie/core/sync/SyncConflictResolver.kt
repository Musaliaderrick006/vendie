package com.musalia.vendie.core.sync

enum class SyncEntityKind {
    FINANCIAL_ENTRY,
    PAYMENT,
    BUSINESS_PROFILE,
    CATALOG_ITEM,
    CUSTOMER
}

enum class SyncResolutionAction {
    SKIP_DUPLICATE,
    MARK_SYNCED_CONFIRMED,
    APPEND_BOTH,
    APPLY_REMOTE_AND_FLAG_CONFLICT,
    KEEP_LOCAL_AND_RETRY
}

data class SyncConflictInput(
    val idempotencyKey: String,
    val entityKind: SyncEntityKind,
    val localVersion: Long,
    val remoteVersion: Long,
    val serverAlreadyAcceptedKey: Boolean,
    val localUpdatedAtEpochMs: Long,
    val remoteUpdatedAtEpochMs: Long
)

data class SyncConflictDecision(
    val action: SyncResolutionAction,
    val reason: String,
    val requiresUserReview: Boolean = false
)

object SyncConflictResolver {
    fun resolve(input: SyncConflictInput): SyncConflictDecision {
        if (input.serverAlreadyAcceptedKey) {
            return SyncConflictDecision(
                action = SyncResolutionAction.MARK_SYNCED_CONFIRMED,
                reason = "Idempotency key ${input.idempotencyKey} already accepted by server (lost-response or duplicate replay)."
            )
        }

        if (input.entityKind == SyncEntityKind.FINANCIAL_ENTRY || input.entityKind == SyncEntityKind.PAYMENT) {
            return SyncConflictDecision(
                action = SyncResolutionAction.APPEND_BOTH,
                reason = "Financial and payment records are append-only and must never be overwritten during sync."
            )
        }

        if (input.localVersion == input.remoteVersion) {
            return SyncConflictDecision(
                action = SyncResolutionAction.SKIP_DUPLICATE,
                reason = "Local and remote versions match (v${input.localVersion})."
            )
        }

        if (input.remoteUpdatedAtEpochMs > input.localUpdatedAtEpochMs) {
            return SyncConflictDecision(
                action = SyncResolutionAction.APPLY_REMOTE_AND_FLAG_CONFLICT,
                reason = "Remote ${input.entityKind.name} is newer; applied remote and flagged for review.",
                requiresUserReview = true
            )
        }

        return SyncConflictDecision(
            action = SyncResolutionAction.KEEP_LOCAL_AND_RETRY,
            reason = "Local ${input.entityKind.name} is newer; keeping local version for next sync attempt."
        )
    }
}