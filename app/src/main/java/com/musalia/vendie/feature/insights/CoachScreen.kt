package com.musalia.vendie.feature.insights

import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette
import com.musalia.vendie.core.ui.VendieRadius
import com.musalia.vendie.core.ui.VendieSpacing
import com.musalia.vendie.domain.model.CoachInsight
import com.musalia.vendie.domain.model.InsightConfidence
import java.util.Locale

@Composable
fun CoachScreen(
    businessName: String,
    uiState: CoachUiState,
    onSelectPeriod: (ReportingPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(VendieSpacing.Standard),
        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Md)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)) {
                Text(
                    tr("VENDIE COACH"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = VendiePalette.EmeraldPrimary
                )
                Text(businessName, style = MaterialTheme.typography.headlineMedium)
                Text(
                    tr("Deterministic insights from your recorded ledger."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                ReportingPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = uiState.selectedPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        label = { Text(tr(period.label)) }
                    )
                }
            }
        }

        if (uiState.pendingSyncCount > 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(VendieRadius.Button),
                    color = VendiePalette.AmberSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        tr("{0} offline change(s) pending sync.", uiState.pendingSyncCount),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = VendiePalette.AmberAccent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            val s = uiState.periodSummary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(VendieRadius.CardLarge),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(VendieSpacing.Standard),
                    verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)
                ) {
                    Text(
                        tr("Summary ({0})", tr(s.label)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    MetricRow("Sales", formatMoney(uiState.currencyCode, s.salesCents))
                    MetricRow("Credit repaid", formatMoney(uiState.currencyCode, s.repaymentsCents))
                    MetricRow("Expenses", formatMoney(uiState.currencyCode, s.expensesCents))
                    MetricRow(
                        "Net cashflow",
                        formatMoney(uiState.currencyCode, s.netCashflowCents),
                        emphasize = true
                    )
                    Text(
                        tr("{0} ledger entry(ies) included", s.entryCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(uiState.insights) { insight ->
            InsightCard(insight)
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String, emphasize: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            tr(label),
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            value,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            color = if (emphasize) VendiePalette.EmeraldPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun InsightCard(insight: CoachInsight) {
    val badgeBg = when (insight.confidence) {
        InsightConfidence.HIGH -> VendiePalette.EmeraldSoft
        InsightConfidence.MEDIUM -> VendiePalette.AmberSoft
        InsightConfidence.INSUFFICIENT_DATA -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when (insight.confidence) {
        InsightConfidence.HIGH -> VendiePalette.EmeraldDark
        InsightConfidence.MEDIUM -> VendiePalette.AmberAccent
        InsightConfidence.INSUFFICIENT_DATA -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VendieRadius.Card),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(VendieSpacing.Standard),
            verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(insight.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(VendieRadius.Pill), color = badgeBg) {
                    Text(
                        tr(insight.confidence.name.replace('_', ' ')),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(insight.explanation, style = MaterialTheme.typography.bodyMedium)
            Text(
                tr("Source: {0}", insight.source),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatMoney(currencyCode: String, cents: Long): String {
    val value = cents / 100.0
    return String.format(Locale.US, "%s %,.2f", currencyCode, value)
}