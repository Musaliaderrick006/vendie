package com.musalia.vendie.feature.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.FilterChip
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
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.ReportBuilder
import com.musalia.vendie.domain.model.ReportRange
import com.musalia.vendie.domain.model.LedgerEntryRecord
import java.util.Locale

@Composable
fun InsightsScreen(
    businessName: String,
    currencyCode: String,
    summary: BusinessSummary,
    entries: List<LedgerEntryRecord>,
    items: List<CatalogItemRecord>,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }
    var range by remember { mutableStateOf(ReportRange.TODAY) }
    val now = System.currentTimeMillis()
    val start = range.startEpochMs(now)
    val report = ReportBuilder.build(entries, items, start, now)
    val breakdownRows = entries
        .filter { it.createdAtEpochMs in start..now }
        .filter { it.type == LedgerEntryType.SALE || it.type == LedgerEntryType.CREDIT_PAYMENT }
        .groupBy { it.paymentMethod }
        .map { (method, lines) -> method to lines.sumOf { it.amountCents } }
        .sortedByDescending { it.second }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ANALYTICS", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                Text("Insights • $businessName", style = MaterialTheme.typography.headlineMedium)
                Text("${report.entryCount} records in this period", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportRange.entries.forEach { option ->
                    FilterChip(selected = range == option, onClick = { range = option }, label = { Text(option.label) })
                }
            }
        }

        item {
            ReportCard("Money") {
                MetricRow("Sales", formatMoney(report.salesCents, currencyCode))
                MetricRow("Sold on credit", formatMoney(report.creditSalesCents, currencyCode))
                MetricRow("Money received", formatMoney(report.cashReceivedCents, currencyCode))
                MetricRow("Expenses", formatMoney(report.expensesCents, currencyCode))
                HorizontalDivider(color = VendiePalette.OutlineSoft)
                MetricRow("Money received minus expenses", formatMoney(report.netCashCents, currencyCode), emphasize = true)
                MetricRow("Customers owe you (all time)", formatMoney(summary.openCreditCents, currencyCode))
            }
        }

        item {
            ReportCard("Estimated profit") {
                MetricRow("Sales", formatMoney(report.salesCents, currencyCode))
                MetricRow("Cost of goods sold", formatMoney(report.costOfGoodsCents, currencyCode))
                MetricRow("Expenses", formatMoney(report.expensesCents, currencyCode))
                HorizontalDivider(color = VendiePalette.OutlineSoft)
                MetricRow("Estimated profit", formatMoney(report.estimatedProfitCents, currencyCode), emphasize = true)
                Text(
                    "An estimate using each item's current cost price. Do not record stock purchases as expenses too, or they are counted twice." +
                        if (report.uncostedSalesCents > 0L) " ${formatMoney(report.uncostedSalesCents, currencyCode)} of sales have no cost price, so profit may look too high." else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (report.topItems.isNotEmpty()) {
            item {
                ReportCard("Best sellers") {
                    report.topItems.forEach { line ->
                        MetricRow("${line.name} × ${line.quantity}", formatMoney(line.amountCents, currencyCode))
                    }
                }
            }
        }

        if (report.topCustomers.isNotEmpty()) {
            item {
                ReportCard("Top customers") {
                    report.topCustomers.forEach { line ->
                        MetricRow(line.name, formatMoney(line.amountCents, currencyCode))
                    }
                }
            }
        }

        if (breakdownRows.isNotEmpty()) {
            item {
                ReportCard("How you were paid") {
                    breakdownRows.forEach { (method, amount) ->
                        MetricRow(
                            when (method) {
                                PaymentMethod.CASH -> "Cash"
                                PaymentMethod.MOBILE_MONEY -> "M-Pesa"
                                PaymentMethod.BANK_TRANSFER -> "Bank"
                                PaymentMethod.CREDIT -> "On credit"
                            },
                            formatMoney(amount, currencyCode)
                        )
                    }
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
private fun ReportCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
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