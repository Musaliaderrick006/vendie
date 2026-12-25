package com.musalia.vendie.domain.model

enum class LedgerEntryType {
    SALE,
    EXPENSE,
    CREDIT_PAYMENT
}

enum class PaymentMethod {
    CASH,
    MOBILE_MONEY,
    BANK_TRANSFER,
    CREDIT
}

enum class CreditStatus {
    OPEN,
    PARTIAL,
    SETTLED
}

data class LedgerEntryRecord(
    val id: String,
    val businessId: String,
    val type: LedgerEntryType,
    val paymentMethod: PaymentMethod,
    val amountCents: Long,
    val catalogItemId: String?,
    val quantity: Double?,
    val customerName: String?,
    val note: String?,
    val createdAtEpochMs: Long
)

data class CreditAccountRecord(
    val id: String,
    val businessId: String,
    val customerName: String,
    val phone: String?,
    val totalOwedCents: Long,
    val balanceRemainingCents: Long,
    val status: CreditStatus,
    val updatedAtEpochMs: Long
)