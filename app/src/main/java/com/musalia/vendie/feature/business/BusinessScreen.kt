package com.musalia.vendie.feature.business

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.StockMovementType
import java.util.Locale

@Composable
fun BusinessScreen(
    businessName: String,
    currencyCode: String,
    uiState: CatalogUiState,
    onCreateItem: (
        name: String,
        sku: String?,
        unitLabel: String,
        costMajor: String,
        sellingMajor: String,
        openingQty: String,
        lowStock: String,
        onSuccess: () -> Unit
    ) -> Unit,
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
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(businessName, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${uiState.items.size} items • $lowStockCount low stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lowStockCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { showAddDialog = true }) { Text("+ Item") }
            }
        }

        uiState.errorMessage?.let { msg ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(msg, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                        TextButton(onClick = onDismissMessages) { Text("Dismiss") }
                    }
                }
            }
        }

        uiState.statusMessage?.let { msg ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(msg, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        TextButton(onClick = onDismissMessages) { Text("OK") }
                    }
                }
            }
        }

        if (uiState.items.isEmpty()) {
            item {
                Text(
                    "No catalog items yet. Tap + Item to add products or services for $businessName.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(uiState.items, key = { it.id }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatMoney(item.sellingPriceCents, currencyCode),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        "Stock: ${item.quantityOnHand} ${item.unitLabel} • Cost: ${formatMoney(item.costPriceCents, currencyCode)}" +
                            (item.sku?.let { " • SKU: $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            adjustQty = "1"
                            adjustNote = ""
                            adjustTarget = item to StockMovementType.RESTOCK
                        }) { Text("Restock") }
                        OutlinedButton(onClick = {
                            adjustQty = "1"
                            adjustNote = ""
                            adjustTarget = item to StockMovementType.SALE_DEDUCTION
                        }) { Text("Deduct") }
                    }
                }
            }
        }

        if (uiState.movements.isNotEmpty()) {
            item {
                Text("Recent Stock Movements", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }
            items(uiState.movements.take(10), key = { it.id }) { mv ->
                val sign = if (mv.quantityDelta >= 0) "+" else ""
                Text(
                    "${mv.type.name}: $sign${mv.quantityDelta}" + (mv.note?.let { " ($it)" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showAddDialog) {
        AddCatalogItemDialog(
            currencyCode = currencyCode,
            isSaving = uiState.isSaving,
            onDismiss = { showAddDialog = false },
            onSubmit = { name, sku, unit, cost, sell, qty, low ->
                onCreateItem(name, sku, unit, cost, sell, qty, low) { showAddDialog = false }
            }
        )
    }

    adjustTarget?.let { (item, type) ->
        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            title = { Text("${if (type == StockMovementType.RESTOCK) "Restock" else "Deduct"} ${item.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = adjustQty,
                        onValueChange = { adjustQty = it },
                        label = { Text("Quantity (${item.unitLabel})") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = adjustNote,
                        onValueChange = { adjustNote = it },
                        label = { Text("Note (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAdjustStock(item.id, type, adjustQty, adjustNote.ifBlank { null })
                    adjustTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { adjustTarget = null }) { Text("Cancel") }
            }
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
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (e.g., pcs, pack, kg)") }, singleLine = true)
                OutlinedTextField(cost, { cost = it }, label = { Text("Cost ($currencyCode)") }, singleLine = true)
                OutlinedTextField(sell, { sell = it }, label = { Text("Selling ($currencyCode)") }, singleLine = true)
                OutlinedTextField(qty, { qty = it }, label = { Text("Opening Stock") }, singleLine = true)
                OutlinedTextField(low, { low = it }, label = { Text("Low Stock Alert") }, singleLine = true)
                OutlinedTextField(sku, { sku = it }, label = { Text("SKU (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = { onSubmit(name, sku.ifBlank { null }, unit, cost, sell, qty, low) }
            ) { Text(if (isSaving) "Saving..." else "Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun formatMoney(cents: Long, currencyCode: String): String {
    val major = cents / 100.0
    return String.format(Locale.US, "%s %,.2f", currencyCode, major)
}