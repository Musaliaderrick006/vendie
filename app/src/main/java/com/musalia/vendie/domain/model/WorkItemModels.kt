package com.musalia.vendie.domain.model

enum class WorkItemKind { ORDER, JOB, APPOINTMENT }
enum class WorkItemStatus { PENDING, IN_PROGRESS, COMPLETED, CANCELLED }

data class WorkItemRecord(
    val id: String,
    val businessId: String,
    val kind: WorkItemKind,
    val title: String,
    val customerName: String?,
    val status: WorkItemStatus,
    val estimatedAmountCents: Long?,
    val scheduledAtEpochMs: Long?,
    val createdAtEpochMs: Long
)

data class PeriodSummary(
    val label: String,
    val salesCents: Long,
    val repaymentsCents: Long,
    val expensesCents: Long,
    val netCashflowCents: Long,
    val entryCount: Int
)

object PeriodReportCalculator {
    fun summarizeRange(
        entries: List<LedgerEntryRecord>,
        startInclusiveEpochMs: Long,
        endInclusiveEpochMs: Long,
        label: String
    ): PeriodSummary {
        val filtered = entries.filter { it.createdAtEpochMs in startInclusiveEpochMs..endInclusiveEpochMs }
        val sales = filtered.filter { it.type == LedgerEntryType.SALE }.sumOf { it.amountCents }
        val repayments = filtered.filter { it.type == LedgerEntryType.CREDIT_PAYMENT }.sumOf { it.amountCents }
        val expenses = filtered.filter { it.type == LedgerEntryType.EXPENSE }.sumOf { it.amountCents }
        return PeriodSummary(
            label = label,
            salesCents = sales,
            repaymentsCents = repayments,
            expensesCents = expenses,
            netCashflowCents = sales + repayments - expenses -
                filtered.filter { it.type == LedgerEntryType.SALE && it.paymentMethod == PaymentMethod.CREDIT }
                    .sumOf { it.amountCents },
            entryCount = filtered.size
        )
    }
}