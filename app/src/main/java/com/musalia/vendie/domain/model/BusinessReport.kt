package com.musalia.vendie.domain.model

import java.util.Calendar

enum class ReportRange(val label: String, private val days: Int?) {
    TODAY("Today", 1),
    WEEK("7 days", 7),
    MONTH("30 days", 30),
    ALL("All", null);

    /** Calendar days: "Today" starts at midnight on this phone. */
    fun startEpochMs(nowEpochMs: Long): Long {
        val count = days ?: return 0L
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = nowEpochMs
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.add(Calendar.DAY_OF_YEAR, -(count - 1))
        return calendar.timeInMillis.coerceAtLeast(0L)
    }
}

data class RankedLine(val name: String, val amountCents: Long, val quantity: Double? = null)

data class BusinessReport(
    val salesCents: Long,
    val cashReceivedCents: Long,
    val creditSalesCents: Long,
    val expensesCents: Long,
    val netCashCents: Long,
    val costOfGoodsCents: Long,
    /** Sales with no known cost, so the profit estimate may be too high. */
    val uncostedSalesCents: Long,
    val estimatedProfitCents: Long,
    val entryCount: Int,
    val topItems: List<RankedLine>,
    val topCustomers: List<RankedLine>
)

object ReportBuilder {
    fun build(
        entries: List<LedgerEntryRecord>,
        items: List<CatalogItemRecord>,
        startEpochMs: Long,
        endEpochMs: Long
    ): BusinessReport {
        val inRange = entries.filter { it.createdAtEpochMs in startEpochMs..endEpochMs }
        val sales = inRange.filter { it.type == LedgerEntryType.SALE }
        val salesTotal = sales.sumOf { it.amountCents }
        val creditSales = sales.filter { it.paymentMethod == PaymentMethod.CREDIT }.sumOf { it.amountCents }
        val repaid = inRange.filter { it.type == LedgerEntryType.CREDIT_PAYMENT }.sumOf { it.amountCents }
        val expenses = inRange.filter { it.type == LedgerEntryType.EXPENSE }.sumOf { it.amountCents }
        val cash = salesTotal - creditSales + repaid

        val itemsById = items.associateBy { it.id }
        fun cost(entry: LedgerEntryRecord): Long = itemsById[entry.catalogItemId]?.costPriceCents ?: 0L
        val costOfGoods = sales.sumOf { Math.round(cost(it) * (it.quantity ?: 0.0)) }
        val uncosted = sales.filter { cost(it) == 0L }.sumOf { it.amountCents }

        val topItems = sales.filter { it.catalogItemId != null }
            .groupBy { it.catalogItemId }
            .map { (id, lines) ->
                RankedLine(
                    name = itemsById[id]?.name ?: "Removed item",
                    amountCents = lines.sumOf { it.amountCents },
                    quantity = lines.sumOf { it.quantity ?: 0.0 }
                )
            }
            .filter { it.amountCents > 0L }
            .sortedByDescending { it.amountCents }
            .take(5)

        val topCustomers = sales.filter { !it.customerName.isNullOrBlank() }
            .groupBy { it.customerName!!.trim().lowercase() }
            .map { (_, lines) -> RankedLine(lines.first().customerName!!.trim(), lines.sumOf { it.amountCents }) }
            .filter { it.amountCents > 0L }
            .sortedByDescending { it.amountCents }
            .take(5)

        return BusinessReport(
            salesCents = salesTotal,
            cashReceivedCents = cash,
            creditSalesCents = creditSales,
            expensesCents = expenses,
            netCashCents = cash - expenses,
            costOfGoodsCents = costOfGoods,
            uncostedSalesCents = uncosted,
            estimatedProfitCents = salesTotal - costOfGoods - expenses,
            entryCount = inRange.size,
            topItems = topItems,
            topCustomers = topCustomers
        )
    }
}
