package com.musalia.vendie.feature.business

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.StockMovementType
import java.util.Locale

@Composable
fun BusinessScreen(
    businessName: String,
    currencyCode: String,
    uiState: CatalogUiState,
    onCreateItem: (String, String?, String, String, String, String, String, () -> Unit) -> Unit,
    onAdjustStock: (itemId: String, type: StockMovementType, qtyText: String, note: String?) -> Unit,
    onDismissMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<Pair<CatalogItemRecord, StockMovementType>?>(null) }
    var adjustQty by remember { mutableStateOf("1") }
    var adjustNote by remember { mutableStateOf("") }
    val lowStockCount = uiState.items.count { it.isLowStock }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("CATALOG & STOCK", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                    Text(businessName, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${uiState.items.size} items • $lowStockCount low stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lowStockCount > 0) VendiePalette.Danger else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { showAddDialog = true }, shape = RoundedCornerShape(12.dp)) { Text("+ Item") }
            }
        }

        uiState.errorMessage?.let { msg ->
            item { StatusBanner(msg, isError = true, onDismiss = onDismissMessages) }
        }
        uiState.statusMessage?.let { msg ->
            item { StatusBanner(msg, isError = false, onDismiss = onDismissMessages) }
        }

        if (uiState.items.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("No items yet", style = MaterialTheme.typography.titleMedium)
                        Text("Tap + Item to add products or services for $businessName.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(uiState.items, key = { it.id }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Cost: ${formatMoney(item.costPriceCents, currencyCode)}" + (item.sku?.let { " • SKU: $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(formatMoney(item.sellingPriceCents, currencyCode), style = MaterialTheme.typography.titleMedium, color = VendiePalette.EmeraldPrimary)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (item.isLowStock) VendiePalette.DangerSoft else VendiePalette.EmeraldSoft
                        ) {
                            Text(
                                "${item.quantityOnHand} ${item.unitLabel}" + if (item.isLowStock) " • Low" else " in stock",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.isLowStock) VendiePalette.Danger else VendiePalette.EmeraldDark
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = {
                                adjustQty = "1"; adjustNote = ""; adjustTarget = item to StockMovementType.RESTOCK
                            }) { Text("Restock") }
                            OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = {
                                adjustQty = "1"; adjustNote = ""; adjustTarget = item to StockMovementType.SALE_DEDUCTION
                            }) { Text("Deduct") }
                        }
                    }
                }
            }
        }

        if (uiState.movements.isNotEmpty()) {
            item { Text("Recent Stock Movements", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp)) }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.movements.take(10).forEach { mv ->
                            val sign = if (mv.quantityDelta >= 0) "+" else ""
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(mv.type.name.replace('_', ' ') + (mv.note?.let { " • $it" } ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Text("$sign${mv.quantityDelta}", style = MaterialTheme.typography.labelLarge, color = if (mv.quantityDelta >= 0) VendiePalette.EmeraldPrimary else VendiePalette.Danger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCatalogItemDialog(currencyCode, uiState.isSaving, { showAddDialog = false }) { name, sku, unit, cost, sell, qty, low ->
            onCreateItem(name, sku, unit, cost, sell, qty, low) { showAddDialog = false }
        }
    }

    adjustTarget?.let { (item, type) ->
        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            title = { Text("${if (type == StockMovementType.RESTOCK) "Restock" else "Deduct"} ${item.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(adjustQty, { adjustQty = it }, label = { Text("Quantity (${item.unitLabel})") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(adjustNote, { adjustNote = it }, label = { Text("Note (optional)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = {
                TextButton(onClick = { onAdjustStock(item.id, type, adjustQty, adjustNote.ifBlank { null }); adjustTarget = null }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { adjustTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AddCatalogItemDialog(
    currencyCode: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String?, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("unit") }
    var cost by remember { mutableStateOf("0") }
    var sell by remember { mutableStateOf("0") }
    var qty by remember { mutableStateOf("0") }
    var low by remember { mutableStateOf("5") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Catalog Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (pcs, pack, kg)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(cost, { cost = it }, label = { Text("Cost ($currencyCode)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(sell, { sell = it }, label = { Text("Selling ($currencyCode)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(qty, { qty = it }, label = { Text("Opening Stock") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(low, { low = it }, label = { Text("Low Stock Alert") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(sku, { sku = it }, label = { Text("SKU (optional)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving, onClick = { onSubmit(name, sku.ifBlank { null }, unit, cost, sell, qty, low) }) {
                Text(if (isSaving) "Saving..." else "Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun StatusBanner(message: String, isError: Boolean, onDismiss: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isError) VendiePalette.DangerSoft else VendiePalette.EmeraldSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(message, color = if (isError) VendiePalette.Danger else VendiePalette.EmeraldDark, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text(if (isError) "Dismiss" else "OK") }
        }
    }
}

private fun formatMoney(cents: Long, currencyCode: String): String =
    String.format(Locale.US, "%s %,.2f", currencyCode, cents / 100.0)