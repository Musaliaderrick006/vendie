package com.musalia.vendie.domain.model

data class SaleForm(
    val total: String,
    val cash: String,
    val mpesa: String,
    val bank: String,
    val mpesaReference: String,
    val catalogItemId: String?,
    val quantity: String,
    val customerName: String,
    val customerPhone: String,
    val note: String
)

object SaleCheckout {
    /**
     * Splits a sale total into payment legs. Anything not paid becomes a CREDIT (Madeni) leg.
     * Extra cash is treated as change and is not recorded as income.
     */
    fun legs(totalCents: Long, cashCents: Long, mpesaCents: Long, bankCents: Long): Result<List<PaymentLeg>> {
        if (totalCents <= 0L) return failure("Sale amount must be greater than zero.")
        if (cashCents < 0L || mpesaCents < 0L || bankCents < 0L) return failure("Payments cannot be negative.")
        val electronic = mpesaCents + bankCents
        if (electronic > totalCents) return failure("M-Pesa and bank payments are more than the sale total.")
        val cashKept = minOf(cashCents, totalCents - electronic)
        val unpaid = totalCents - electronic - cashKept
        return Result.success(
            listOf(
                PaymentLeg(PaymentMethod.CASH, cashKept),
                PaymentLeg(PaymentMethod.MOBILE_MONEY, mpesaCents),
                PaymentLeg(PaymentMethod.BANK_TRANSFER, bankCents),
                PaymentLeg(PaymentMethod.CREDIT, unpaid)
            ).filter { it.amountCents > 0L }
        )
    }

    private fun failure(message: String) = Result.failure<List<PaymentLeg>>(IllegalArgumentException(message))
}
