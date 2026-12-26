package com.musalia.vendie.domain.model

enum class AdjustmentKind { REVERSAL, CORRECTION }

data class LedgerAdjustmentSpec(
    val originalEntryId: String,
    val kind: AdjustmentKind,
    val deltaAmountCents: Long,
    val reason: String
)

object LedgerAdjustmentPolicy {
    fun adjustmentLabel(kind: AdjustmentKind, originalEntryId: String): String = when (kind) {
        AdjustmentKind.REVERSAL -> "Reversal of "
        AdjustmentKind.CORRECTION -> "Correction for "
    }
    fun buildAdjustment(
        originalEntryId: String,
        originalAmountCents: Long,
        kind: AdjustmentKind,
        reason: String,
        correctedAmountCents: Long? = null
    ): Result<LedgerAdjustmentSpec> {
        val cleanReason = reason.trim()
        if (cleanReason.isEmpty()) {
            return Result.failure(IllegalArgumentException("Adjustment reason is required."))
        }
        val delta = when (kind) {
            AdjustmentKind.REVERSAL -> -kotlin.math.abs(originalAmountCents)
            AdjustmentKind.CORRECTION -> {
                val target = correctedAmountCents
                    ?: return Result.failure(IllegalArgumentException("Corrected amount is required."))
                if (target < 0L) {
                    return Result.failure(IllegalArgumentException("Corrected amount cannot be negative."))
                }
                target - originalAmountCents
            }
        }
        return Result.success(
            LedgerAdjustmentSpec(
                originalEntryId = originalEntryId,
                kind = kind,
                deltaAmountCents = delta,
                reason = cleanReason
            )
        )
    }
}