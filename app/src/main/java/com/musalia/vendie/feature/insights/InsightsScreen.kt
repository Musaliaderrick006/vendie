package com.musalia.vendie.feature.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.dp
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
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Insights • $businessName", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${summary.transactionCount} total ledger entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Cashflow & Credit", style = MaterialTheme.typography.titleMedium)
                    MetricRow("Total Sales", formatMoney(summary.totalSalesCents, currencyCode))
                    MetricRow("Credit Repaid", formatMoney(summary.totalCreditRepaidCents, currencyCode))
                    MetricRow("Total Expenses", formatMoney(summary.totalExpensesCents, currencyCode))
                    MetricRow("Net Cashflow", formatMoney(summary.netCashflowCents, currencyCode))
                    MetricRow("Open Credit Balance", formatMoney(summary.openCreditCents, currencyCode))
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Inventory Valuation", style = MaterialTheme.typography.titleMedium)
                    MetricRow("Cost Value", formatMoney(summary.inventoryCostValueCents, currencyCode))
                    MetricRow("Retail Value", formatMoney(summary.inventoryRetailValueCents, currencyCode))
                    MetricRow("Est. Potential Margin", formatMoney(summary.estimatedGrossInventoryMarginCents, currencyCode))
                }
            }
        }

        if (breakdownRows.isNotEmpty()) {
            item { Text("Collections by Method", style = MaterialTheme.typography.titleMedium) }
            items(breakdownRows, key = { it.key.name }) { (method, amount) ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(method.name.replace('_', ' '), style = MaterialTheme.typography.bodyMedium)
                        Text(formatMoney(amount, currencyCode), style = MaterialTheme.typography.titleSmall)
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (copiedNotice) "CSV Copied to Clipboard" else "Copy Ledger CSV Summary")
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

private fun formatMoney(cents: Long, currencyCode: String): String =
    String.format(Locale.US, "%s %,.2f", currencyCode, cents / 100.0)