package com.musalia.vendie.domain.model

data class CustomerRecord(
    val id: String,
    val businessId: String,
    val name: String,
    val phone: String?,
    val notes: String?,
    val isActive: Boolean,
    val createdAtEpochMs: Long
)

data class SupplierRecord(
    val id: String,
    val businessId: String,
    val name: String,
    val phone: String?,
    val supplyFocus: String?,
    val notes: String?,
    val isActive: Boolean,
    val createdAtEpochMs: Long
)

data class PaymentSplitLeg(
    val method: PaymentMethod,
    val amountCents: Long,
    val reference: String? = null
)

object SplitPaymentValidator {
    fun reconcile(totalAmountCents: Long, legs: List<PaymentSplitLeg>): Result<Long> {
        if (totalAmountCents <= 0L) return Result.failure(IllegalArgumentException("Total must be positive."))
        if (legs.isEmpty()) return Result.failure(IllegalArgumentException("At least one payment leg is required."))
        if (legs.any { it.amountCents <= 0L }) return Result.failure(IllegalArgumentException("Payment legs must be positive."))
        val sum = legs.sumOf { it.amountCents }
        if (sum > totalAmountCents) return Result.failure(IllegalArgumentException("Payments exceed transaction total."))
        return Result.success(totalAmountCents - sum)
    }
}