package com.musalia.vendie.domain.model

import java.util.Locale

data class BusinessSummary(
    val totalSalesCents: Long,
    val totalExpensesCents: Long,
    val totalCreditRepaidCents: Long,
    val netCashflowCents: Long,
    val openCreditCents: Long,
    val inventoryCostValueCents: Long,
    val inventoryRetailValueCents: Long,
    val lowStockCount: Int,
    val activeItemCount: Int,
    val transactionCount: Int,
    val paymentBreakdownCents: Map<PaymentMethod, Long>
) {
    val estimatedGrossInventoryMarginCents: Long
        get() = inventoryRetailValueCents - inventoryCostValueCents
}

object BusinessAnalytics {
    fun compute(
        items: List<CatalogItemRecord>,
        entries: List<LedgerEntryRecord>,
        creditAccounts: List<CreditAccountRecord>
    ): BusinessSummary {
        val totalSales = entries
            .filter { it.type == LedgerEntryType.SALE }
            .sumOf { it.amountCents }
        val totalExpenses = entries
            .filter { it.type == LedgerEntryType.EXPENSE }
            .sumOf { it.amountCents }
        val totalCreditRepaid = entries
            .filter { it.type == LedgerEntryType.CREDIT_PAYMENT }
            .sumOf { it.amountCents }
        val cashSales = entries
            .filter { it.type == LedgerEntryType.SALE && it.paymentMethod != PaymentMethod.CREDIT }
            .sumOf { it.amountCents }

        val openCredit = creditAccounts.sumOf { it.balanceRemainingCents }
        val activeItems = items.filter { it.isActive }
        val costVal = activeItems.sumOf { (it.costPriceCents * it.quantityOnHand).toLong() }
        val retailVal = activeItems.sumOf { (it.sellingPriceCents * it.quantityOnHand).toLong() }

        val breakdown = entries
            .filter { it.type == LedgerEntryType.SALE || it.type == LedgerEntryType.CREDIT_PAYMENT }
            .groupBy { it.paymentMethod }
            .mapValues { (_, list) -> list.sumOf { it.amountCents } }

        return BusinessSummary(
            totalSalesCents = totalSales,
            totalExpensesCents = totalExpenses,
            totalCreditRepaidCents = totalCreditRepaid,
            netCashflowCents = (cashSales + totalCreditRepaid) - totalExpenses,
            openCreditCents = openCredit,
            inventoryCostValueCents = costVal,
            inventoryRetailValueCents = retailVal,
            lowStockCount = activeItems.count { it.isLowStock },
            activeItemCount = activeItems.size,
            transactionCount = entries.size,
            paymentBreakdownCents = breakdown
        )
    }

    fun toCsvReport(
        businessName: String,
        currencyCode: String,
        entries: List<LedgerEntryRecord>
    ): String {
        val header = "timestamp_ms,type,payment_method,amount_${currencyCode.lowercase(Locale.US)},customer,note"
        val rows = entries.map { e ->
            val major = String.format(Locale.US, "%.2f", e.amountCents / 100.0)
            val cust = (e.customerName ?: "").replace(",", " ")
            val note = (e.note ?: "").replace(",", " ")
            "${e.createdAtEpochMs},${e.type.name},${e.paymentMethod.name},$major,$cust,$note"
        }
        return (listOf("# $businessName ($currencyCode)", header) + rows).joinToString("\n")
    }
}