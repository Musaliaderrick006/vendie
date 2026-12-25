package com.musalia.vendie.feature.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette
import com.musalia.vendie.domain.model.BusinessAnalytics
import com.musalia.vendie.domain.model.BusinessSummary
import com.musalia.vendie.domain.model.LedgerEntryRecord
import java.util.Locale

@Composable
fun InsightsScreen(
    businessName: String,
    currencyCode: String,
    summary: BusinessSummary,
    entries: List<LedgerEntryRecord>,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }
    val breakdownRows = summary.paymentBreakdownCents.entries.sortedByDescending { it.value }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ANALYTICS", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                Text("Insights • $businessName", style = MaterialTheme.typography.headlineMedium)
                Text("${summary.transactionCount} total ledger entries", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cashflow & Credit", style = MaterialTheme.typography.titleMedium)
                    MetricRow("Total Sales", formatMoney(summary.totalSalesCents, currencyCode))
                    MetricRow("Credit Repaid", formatMoney(summary.totalCreditRepaidCents, currencyCode))
                    MetricRow("Total Expenses", formatMoney(summary.totalExpensesCents, currencyCode))
                    HorizontalDivider(color = VendiePalette.OutlineSoft)
                    MetricRow("Net Cashflow", formatMoney(summary.netCashflowCents, currencyCode), emphasize = true)
                    MetricRow("Open Credit Balance", formatMoney(summary.openCreditCents, currencyCode))
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Inventory Valuation", style = MaterialTheme.typography.titleMedium)
                    MetricRow("Cost Value", formatMoney(summary.inventoryCostValueCents, currencyCode))
                    MetricRow("Retail Value", formatMoney(summary.inventoryRetailValueCents, currencyCode))
                    HorizontalDivider(color = VendiePalette.OutlineSoft)
                    MetricRow("Est. Potential Margin", formatMoney(summary.estimatedGrossInventoryMarginCents, currencyCode), emphasize = true)
                }
            }
        }

        if (breakdownRows.isNotEmpty()) {
            item { Text("Collections by Method", style = MaterialTheme.typography.titleMedium) }
            items(breakdownRows, key = { it.key.name }) { (method, amount) ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                    Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(method.name.replace('_', ' '), style = MaterialTheme.typography.bodyMedium)
                        Text(formatMoney(amount, currencyCode), style = MaterialTheme.typography.titleSmall, color = VendiePalette.EmeraldPrimary)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val csv = BusinessAnalytics.toCsvReport(businessName, currencyCode, entries)
                    clipboard.setText(AnnotatedString(csv))
                    copiedNotice = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (copiedNotice) "CSV Copied to Clipboard" else "Copy Ledger CSV Summary")
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (emphasize) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal)
        Text(value, style = MaterialTheme.typography.titleSmall, color = if (emphasize) VendiePalette.EmeraldPrimary else MaterialTheme.colorScheme.onSurface)
    }
}

private fun formatMoney(cents: Long, currencyCode: String): String =
    String.format(Locale.US, "%s %,.2f", currencyCode, cents / 100.0)