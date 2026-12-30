package com.musalia.vendie.feature.business

import androidx.compose.foundation.horizontalScroll
import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.ui.text.input.KeyboardType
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
import com.musalia.vendie.domain.model.IndustryPackType
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.MoneyText
import com.musalia.vendie.domain.model.SERVICE_UNIT
import com.musalia.vendie.domain.model.StockMovementType
import java.util.Locale

@Composable
fun BusinessScreen(
    businessName: String,
    currencyCode: String,
    uiState: CatalogUiState,
    onCreateItem: (String, String?, String, String, String, String, String, () -> Unit) -> Unit,
    onAdjustStock: (itemId: String, type: StockMovementType, qtyText: String, note: String?) -> Unit,
    onUpdateItem: (String, String, String, String, String, String, () -> Unit) -> Unit,
    onArchiveItem: (String, () -> Unit) -> Unit,
    onDismissMessages: () -> Unit,
    modifier: Modifier = Modifier,
    pack: IndustryPackType = IndustryPackType.RETAIL_KIOSK,
    supplierNames: List<String> = emptyList(),
    onRecordPurchase: (itemId: String, qtyText: String, supplier: String, totalCost: String, note: String?) -> Unit
) {
    var buySupplier by remember { mutableStateOf("") }
    var buyCost by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<Pair<CatalogItemRecord, StockMovementType>?>(null) }
    var adjustQty by remember { mutableStateOf("1") }
    var adjustNote by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<CatalogItemRecord?>(null) }
    var search by remember { mutableStateOf("") }
    val visibleItems = uiState.items.filter { it.name.contains(search.trim(), ignoreCase = true) }
    val lowStockCount = uiState.items.count { it.isLowStock }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("CATALOG & STOCK"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                    Text(businessName, style = MaterialTheme.typography.headlineMedium)
                    Text(tr(pack.label), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        tr("{0} items • {1} low stock", uiState.items.size, lowStockCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lowStockCount > 0) VendiePalette.Danger else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { showAddDialog = true }, shape = RoundedCornerShape(12.dp)) { Text(tr("+ Item")) }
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
                        Text(tr("No items yet"), style = MaterialTheme.typography.titleMedium)
                        Text(tr("Tap + Item to add products or services for {0}.", businessName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (uiState.items.isNotEmpty()) {
            item { ItemField(search, { search = it }, "Search products and services") }
        }

        items(visibleItems, key = { it.id }) { item ->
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
                                tr("Cost: {0}", formatMoney(item.costPriceCents, currencyCode)) + (item.sku?.let { " • SKU: $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(formatMoney(item.sellingPriceCents, currencyCode), style = MaterialTheme.typography.titleMedium, color = VendiePalette.EmeraldPrimary)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (item.isLowStock) VendiePalette.DangerSoft else VendiePalette.EmeraldSoft
                    ) {
                        Text(
                            when {
                                item.isService -> tr("Service")
                                item.isLowStock -> tr("{0} {1} • Low", item.quantityOnHand, item.unitLabel)
                                else -> tr("{0} {1} in stock", item.quantityOnHand, item.unitLabel)
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.isLowStock) VendiePalette.Danger else VendiePalette.EmeraldDark
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = {
                            onDismissMessages(); editTarget = item
                        }) { Text(tr("Edit")) }
                        if (!item.isService) {
                            OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = {
                                adjustQty = "1"; adjustNote = ""; buySupplier = ""; buyCost = ""; adjustTarget = item to StockMovementType.RESTOCK
                            }) { Text(tr("Add stock")) }
                            OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = {
                                adjustQty = "1"; adjustNote = ""; adjustTarget = item to StockMovementType.WASTAGE
                            }) { Text(tr("Remove")) }
                        }
                    }
                }
            }
        }

        if (uiState.movements.isNotEmpty()) {
            item { Text(tr("Recent Stock Movements"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp)) }
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.movements.take(10).forEach { mv ->
                            val sign = if (mv.quantityDelta >= 0) "+" else ""
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text((uiState.items.firstOrNull { it.id == mv.itemId }?.name ?: tr("Removed item")) + " • " + tr(mv.type.name.replace('_', ' ')) + (mv.note?.let { " • ${tr(it)}" } ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Text("$sign${mv.quantityDelta}", style = MaterialTheme.typography.labelLarge, color = if (mv.quantityDelta >= 0) VendiePalette.EmeraldPrimary else VendiePalette.Danger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ItemDialog(
            currencyCode = currencyCode,
            existing = null,
            startAsService = !pack.supportsStockTracking,
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { showAddDialog = false; onDismissMessages() },
            onArchive = null
        ) { name, sku, unit, cost, sell, qty, low ->
            onCreateItem(name, sku, unit, cost, sell, qty, low) { showAddDialog = false }
        }
    }

    editTarget?.let { item ->
        ItemDialog(
            currencyCode = currencyCode,
            existing = item,
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { editTarget = null; onDismissMessages() },
            onArchive = { onArchiveItem(item.id) { editTarget = null } }
        ) { name, _, unit, cost, sell, _, low ->
            onUpdateItem(item.id, name, unit, cost, sell, low) { editTarget = null }
        }
    }

    adjustTarget?.let { (item, type) ->
        val adding = type == StockMovementType.RESTOCK
        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            title = { Text(tr(if (adding) "Add stock to {0}" else "Remove stock from {0}", item.name)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!adding) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = type == StockMovementType.WASTAGE,
                                onClick = { adjustTarget = item to StockMovementType.WASTAGE },
                                label = { Text(tr("Damaged")) }
                            )
                            FilterChip(
                                selected = type == StockMovementType.ADJUSTMENT,
                                onClick = { adjustTarget = item to StockMovementType.ADJUSTMENT },
                                label = { Text(tr("Count correction")) }
                            )
                        }
                        Text(tr("To sell an item, use Record Sale."), style = MaterialTheme.typography.bodySmall)
                    }
                    ItemField(adjustQty, { adjustQty = it }, tr("Quantity ({0})", item.unitLabel), KeyboardType.Decimal)
                    if (adding) {
                        if (supplierNames.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                supplierNames.forEach { name ->
                                    FilterChip(selected = buySupplier == name, onClick = { buySupplier = name }, label = { Text(name) })
                                }
                            }
                        }
                        ItemField(buySupplier, { buySupplier = it }, "Supplier (optional)")
                        ItemField(buyCost, { buyCost = it }, tr("Total cost paid (optional)"), KeyboardType.Decimal)
                        Text(tr("A total cost updates this item's buying price."), style = MaterialTheme.typography.bodySmall)
                    }
                    ItemField(adjustNote, { adjustNote = it }, "Note (optional)")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val quantity = if (type == StockMovementType.ADJUSTMENT) "-${adjustQty.trim()}" else adjustQty
                    if (adding) {
                        onRecordPurchase(item.id, quantity, buySupplier, buyCost, adjustNote.ifBlank { null })
                    } else {
                        onAdjustStock(item.id, type, quantity, adjustNote.ifBlank { null })
                    }
                    adjustTarget = null
                }) { Text(tr("Save")) }
            },
            dismissButton = { TextButton(onClick = { adjustTarget = null }) { Text(tr("Cancel")) } }
        )
    }
}

@Composable
private fun ItemDialog(
    currencyCode: String,
    existing: CatalogItemRecord?,
    startAsService: Boolean = false,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onArchive: (() -> Unit)?,
    onSubmit: (String, String?, String, String, String, String, String) -> Unit
) {
    var isService by remember { mutableStateOf(existing?.isService ?: startAsService) }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var sku by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(existing?.takeUnless { it.isService }?.unitLabel ?: "pcs") }
    var cost by remember { mutableStateOf(existing?.let { MoneyText.plain(it.costPriceCents) } ?: "") }
    var sell by remember { mutableStateOf(existing?.let { MoneyText.plain(it.sellingPriceCents) } ?: "") }
    var qty by remember { mutableStateOf("") }
    var low by remember { mutableStateOf(existing?.lowStockThreshold?.toString() ?: "5") }
    var confirmRemove by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) tr("New item") else tr("Edit item")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isService, onClick = { isService = false }, label = { Text(tr("Product")) })
                    FilterChip(selected = isService, onClick = { isService = true }, label = { Text(tr("Service")) })
                }
                ItemField(name, { name = it }, "Name")
                ItemField(sell, { sell = it }, tr("Selling price ({0})", currencyCode), KeyboardType.Decimal)
                ItemField(cost, { cost = it }, tr("Cost price ({0}, optional)", currencyCode), KeyboardType.Decimal)
                if (!isService) {
                    ItemField(unit, { unit = it }, "Unit (pcs, pack, kg)")
                    if (existing == null) ItemField(qty, { qty = it }, "Opening stock", KeyboardType.Decimal)
                    ItemField(low, { low = it }, "Warn me when stock reaches", KeyboardType.Decimal)
                }
                if (existing == null) ItemField(sku, { sku = it }, "SKU (optional)")
                if (onArchive != null) {
                    TextButton(onClick = { if (confirmRemove) onArchive() else confirmRemove = true }) {
                        Text(if (confirmRemove) tr("Tap again to remove") else tr("Remove item"), color = VendiePalette.Danger)
                    }
                }
                errorMessage?.let { Text(tr(it), color = VendiePalette.Danger) }
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving, onClick = {
                onSubmit(
                    name,
                    sku.ifBlank { null },
                    if (isService) SERVICE_UNIT else unit,
                    cost,
                    sell,
                    if (isService) "0" else qty,
                    if (isService) "0" else low
                )
            }) { Text(tr("Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
private fun ItemField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    keyboard: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(tr(label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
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
            Text(tr(message), color = if (isError) VendiePalette.Danger else VendiePalette.EmeraldDark, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text(if (isError) tr("Dismiss") else tr("OK")) }
        }
    }
}

private fun formatMoney(cents: Long, currencyCode: String): String =
    String.format(Locale.US, "%s %,.2f", currencyCode, cents / 100.0)
