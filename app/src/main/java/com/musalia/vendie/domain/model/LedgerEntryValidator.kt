package com.musalia.vendie.domain.model

object LedgerEntryValidator {
    fun validate(
        type: LedgerEntryType,
        amountCents: Long,
        quantity: Double?,
        customerName: String?
    ): Result<Unit> {
        if (amountCents <= 0L) {
            return Result.failure(IllegalArgumentException("Amount must be greater than zero."))
        }
        if (quantity != null && quantity <= 0.0) {
            return Result.failure(IllegalArgumentException("Quantity must be greater than zero."))
        }
        if (type == LedgerEntryType.CREDIT_PAYMENT && customerName.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Customer name is required for credit repayments."))
        }
        return Result.success(Unit)
    }
}