package com.musalia.vendie.feature.insights

import com.musalia.vendie.domain.model.CoachInsight
import com.musalia.vendie.domain.model.PeriodSummary

enum class ReportingPeriod(val label: String, val windowMs: Long) {
    TODAY("Today", 24L * 60L * 60L * 1000L),
    THIS_WEEK("7 Days", 7L * 24L * 60L * 60L * 1000L),
    THIS_MONTH("30 Days", 30L * 24L * 60L * 60L * 1000L)
}

data class CoachUiState(
    val currencyCode: String = "KES",
    val selectedPeriod: ReportingPeriod = ReportingPeriod.THIS_MONTH,
    val periodSummary: PeriodSummary = PeriodSummary(
        label = ReportingPeriod.THIS_MONTH.label,
        salesCents = 0L,
        repaymentsCents = 0L,
        expensesCents = 0L,
        netCashflowCents = 0L,
        entryCount = 0
    ),
    val insights: List<CoachInsight> = emptyList(),
    val pendingSyncCount: Int = 0
)