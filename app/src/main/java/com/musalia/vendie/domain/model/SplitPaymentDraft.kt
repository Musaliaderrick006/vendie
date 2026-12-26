package com.musalia.vendie.domain.model

data class PaymentLeg(
    val method: PaymentMethod,
    val amountCents: Long,
    val reference: String? = null
)

data class SplitPaymentSummary(
    val totalDueCents: Long,
    val totalPaidCents: Long,
    val remainingCents: Long,
    val changeDueCents: Long,
    val isValid: Boolean
)

object SplitPaymentDraft {
    fun summarize(totalDueCents: Long, legs: List<PaymentLeg>): Result<SplitPaymentSummary> {
        if (totalDueCents <= 0L) {
            return Result.failure(IllegalArgumentException("Total due must be greater than zero."))
        }
        if (legs.isEmpty()) {
            return Result.failure(IllegalArgumentException("At least one payment leg is required."))
        }
        if (legs.any { it.amountCents <= 0L }) {
            return Result.failure(IllegalArgumentException("Each payment leg must be greater than zero."))
        }
        val paid = legs.sumOf { it.amountCents }
        val remaining = (totalDueCents - paid).coerceAtLeast(0L)
        val change = (paid - totalDueCents).coerceAtLeast(0L)
        return Result.success(
            SplitPaymentSummary(
                totalDueCents = totalDueCents,
                totalPaidCents = paid,
                remainingCents = remaining,
                changeDueCents = change,
                isValid = true
            )
        )
    }
}