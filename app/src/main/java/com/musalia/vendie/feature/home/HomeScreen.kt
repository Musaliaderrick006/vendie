package com.musalia.vendie.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musalia.vendie.domain.model.BusinessSummary
import java.util.Locale

@Composable
fun HomeScreen(
    businessName: String,
    currencyCode: String,
    summary: BusinessSummary,
    onOpenActivity: () -> Unit,
    onOpenBusiness: () -> Unit,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(businessName, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Live offline overview • $currencyCode",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("Sales", formatMoney(summary.totalSalesCents, currencyCode), Modifier.weight(1f))
                KpiCard("Net Cashflow", formatMoney(summary.netCashflowCents, currencyCode), Modifier.weight(1f))
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("Expenses", formatMoney(summary.totalExpensesCents, currencyCode), Modifier.weight(1f))
                KpiCard("Open Credit", formatMoney(summary.openCreditCents, currencyCode), Modifier.weight(1f))
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Stock Snapshot", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${summary.activeItemCount} active items • ${summary.lowStockCount} low stock",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (summary.lowStockCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Retail value: ${formatMoney(summary.inventoryRetailValueCents, currencyCode)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenActivity, modifier = Modifier.weight(1f)) { Text("Record Sale") }
                OutlinedButton(onClick = onOpenBusiness, modifier = Modifier.weight(1f)) { Text("Manage Stock") }
            }
        }

        item {
            OutlinedButton(onClick = onOpenInsights, modifier = Modifier.fillMaxWidth()) {
                Text("View Full Insights & CSV Export")
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

private fun formatMoney(cents: Long, currencyCode: String): String =
    String.format(Locale.US, "%s %,.2f", currencyCode, cents / 100.0)