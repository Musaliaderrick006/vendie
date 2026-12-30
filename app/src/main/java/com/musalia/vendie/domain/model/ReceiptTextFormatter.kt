package com.musalia.vendie.domain.model

import com.musalia.vendie.core.common.tr
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptTextFormatter {
    /** One receipt for a whole sale, including every part of a split or part payment. */
    fun formatSale(
        businessName: String,
        currencyCode: String,
        legs: List<LedgerEntryRecord>,
        itemName: String?
    ): String {
        val first = legs.minByOrNull { it.id } ?: return ""
        fun money(cents: Long) = MoneyText.format(cents, currencyCode.trim().uppercase())
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date(first.createdAtEpochMs))
        val lines = mutableListOf(
            businessName.trim(),
            tr("Receipt #{0}", first.id.take(8).uppercase()),
            date
        )
        if (itemName != null) {
            val quantity = legs.firstNotNullOfOrNull { it.quantity }
                ?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
            lines += if (quantity != null) "$itemName x $quantity" else itemName
        }
        lines += tr("Total: {0}", money(legs.sumOf { it.amountCents }))
        legs.sortedBy { it.paymentMethod.ordinal }.forEach { leg ->
            val label = if (leg.paymentMethod == PaymentMethod.CREDIT) "Not yet paid" else leg.paymentMethod.name.replace('_', ' ')
            lines += "${tr(label)}: ${money(leg.amountCents)}"
        }
        legs.firstNotNullOfOrNull { it.customerName?.takeIf { name -> name.isNotBlank() } }
            ?.let { lines += tr("Customer: {0}", it.trim()) }
        return lines.joinToString("\n")
    }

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