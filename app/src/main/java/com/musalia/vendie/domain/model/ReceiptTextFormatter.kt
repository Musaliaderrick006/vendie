package com.musalia.vendie.domain.model

import java.util.Locale

object ReceiptTextFormatter {
    fun format(
        businessName: String,
        currencyCode: String,
        entry: LedgerEntryRecord
    ): String {
        val amount = String.format(Locale.US, "%s %,.2f", currencyCode.trim().uppercase(), entry.amountCents / 100.0)
        val lines = mutableListOf(
            businessName.trim(),
            "Receipt #${entry.id.take(8).uppercase()}",
            "Type: ${entry.type.name.replace('_', ' ')}",
            "Payment: ${entry.paymentMethod.name.replace('_', ' ')}",
            "Amount: $amount"
        )
        entry.customerName?.takeIf { it.isNotBlank() }?.let { lines += "Customer: ${it.trim()}" }
        entry.note?.takeIf { it.isNotBlank() }?.let { lines += "Note: ${it.trim()}" }
        lines += "Recorded offline with Vendie"
        return lines.joinToString("\n")
    }
}