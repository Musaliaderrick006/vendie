package com.musalia.vendie.feature.business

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import com.musalia.vendie.core.ui.VendieRadius
import com.musalia.vendie.core.ui.VendieSpacing
import com.musalia.vendie.domain.model.CustomerRecord
import com.musalia.vendie.domain.model.MoneyText
import com.musalia.vendie.domain.model.SupplierRecord

@Composable
fun DirectoryScreen(
    businessName: String,
    uiState: DirectoryUiState,
    onSelectTab: (DirectoryTab) -> Unit,
    onAddCustomer: (String, String?, String?, () -> Unit) -> Unit,
    onAddSupplier: (String, String?, String?, String?, () -> Unit) -> Unit,
    onDismissMessages: () -> Unit,
    currencyCode: String,
    debtByName: Map<String, Long>,
    onUpdateCustomer: (String, String, String?, String?, () -> Unit) -> Unit,
    onUpdateSupplier: (String, String, String?, String?, String?, () -> Unit) -> Unit,
    onRemoveContact: (String, Boolean, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editCustomer by remember { mutableStateOf<CustomerRecord?>(null) }
    var editSupplier by remember { mutableStateOf<SupplierRecord?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(VendieSpacing.Standard),
        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        tr("DIRECTORY"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = VendiePalette.EmeraldPrimary
                    )
                    Text(businessName, style = MaterialTheme.typography.headlineMedium)
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(VendieRadius.Input)
                ) {
                    Text(
                        if (uiState.activeTab == DirectoryTab.CUSTOMERS) tr("+ Customer") else tr("+ Supplier")
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                FilterChip(
                    selected = uiState.activeTab == DirectoryTab.CUSTOMERS,
                    onClick = { onSelectTab(DirectoryTab.CUSTOMERS) },
                    label = { Text(tr("Customers ({0})", uiState.customers.size)) }
                )
                FilterChip(
                    selected = uiState.activeTab == DirectoryTab.SUPPLIERS,
                    onClick = { onSelectTab(DirectoryTab.SUPPLIERS) },
                    label = { Text(tr("Suppliers ({0})", uiState.suppliers.size)) }
                )
            }
        }

        uiState.errorMessage?.let { msg ->
            item { DirectoryBanner(msg, isError = true, onDismiss = onDismissMessages) }
        }
        uiState.statusMessage?.let { msg ->
            item { DirectoryBanner(msg, isError = false, onDismiss = onDismissMessages) }
        }

        when (uiState.activeTab) {
            DirectoryTab.CUSTOMERS -> {
                if (uiState.customers.isEmpty()) {
                    item {
                        DirectoryEmptyCard(
                            title = tr("No customers yet"),
                            body = tr("Add repeat buyers or credit (Madeni) accounts for {0}.", businessName)
                        )
                    }
                } else {
                    items(uiState.customers, key = { it.id }) { customer ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(VendieRadius.Card),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(VendieSpacing.Standard),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(customer.name, style = MaterialTheme.typography.titleMedium)
                                val owed = debtByName[customer.name.lowercase()] ?: 0L
                                if (owed > 0L) {
                                    Text(tr("Owes {0}", MoneyText.format(owed, currencyCode)), color = VendiePalette.Danger)
                                }
                                customer.phone?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = VendiePalette.EmeraldPrimary)
                                }
                                customer.notes?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { onDismissMessages(); editCustomer = customer }) { Text(tr("Edit")) }
                            }
                        }
                    }
                }
            }

            DirectoryTab.SUPPLIERS -> {
                if (uiState.suppliers.isEmpty()) {
                    item {
                        DirectoryEmptyCard(
                            title = tr("No suppliers yet"),
                            body = tr("Track wholesalers, distributors, and stock vendors for {0}.", businessName)
                        )
                    }
                } else {
                    items(uiState.suppliers, key = { it.id }) { supplier ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(VendieRadius.Card),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(VendieSpacing.Standard),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(supplier.name, style = MaterialTheme.typography.titleMedium)
                                supplier.supplyFocus?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = VendiePalette.AmberAccent, fontWeight = FontWeight.Bold)
                                }
                                supplier.phone?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = VendiePalette.EmeraldPrimary)
                                }
                                supplier.notes?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { onDismissMessages(); editSupplier = supplier }) { Text(tr("Edit")) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddDirectoryEntryDialog(
            isCustomer = uiState.activeTab == DirectoryTab.CUSTOMERS,
            isSaving = uiState.isSaving,
            onDismiss = { showAddDialog = false },
            onSaveCustomer = { name, phone, notes ->
                onAddCustomer(name, phone, notes) { showAddDialog = false }
            },
            onSaveSupplier = { name, phone, focus, notes ->
                onAddSupplier(name, phone, focus, notes) { showAddDialog = false }
            }
        )
    }

    editCustomer?.let { customer ->
        val owes = (debtByName[customer.name.lowercase()] ?: 0L) > 0L
        EditContactDialog(
            isCustomer = true,
            initialName = customer.name,
            initialPhone = customer.phone.orEmpty(),
            initialFocus = "",
            initialNotes = customer.notes.orEmpty(),
            locked = owes,
            errorMessage = uiState.errorMessage,
            onDismiss = { editCustomer = null; onDismissMessages() },
            onRemove = { onRemoveContact(customer.id, true) { editCustomer = null } }
        ) { name, phone, _, notes ->
            onUpdateCustomer(customer.id, name, phone, notes) { editCustomer = null }
        }
    }

    editSupplier?.let { supplier ->
        EditContactDialog(
            isCustomer = false,
            initialName = supplier.name,
            initialPhone = supplier.phone.orEmpty(),
            initialFocus = supplier.supplyFocus.orEmpty(),
            initialNotes = supplier.notes.orEmpty(),
            locked = false,
            errorMessage = uiState.errorMessage,
            onDismiss = { editSupplier = null; onDismissMessages() },
            onRemove = { onRemoveContact(supplier.id, false) { editSupplier = null } }
        ) { name, phone, focus, notes ->
            onUpdateSupplier(supplier.id, name, phone, focus, notes) { editSupplier = null }
        }
    }
}

@Composable
private fun EditContactDialog(
    isCustomer: Boolean,
    initialName: String,
    initialPhone: String,
    initialFocus: String,
    initialNotes: String,
    locked: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onRemove: () -> Unit,
    onSave: (String, String?, String?, String?) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var focus by remember { mutableStateOf(initialFocus) }
    var notes by remember { mutableStateOf(initialNotes) }
    var confirmRemove by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isCustomer) tr("Edit customer") else tr("Edit supplier")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                OutlinedTextField(name, { name = it }, enabled = !locked, label = { Text(tr("Name *")) }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(tr("Phone")) }, singleLine = true)
                if (!isCustomer) {
                    OutlinedTextField(focus, { focus = it }, label = { Text(tr("What they supply")) }, singleLine = true)
                }
                OutlinedTextField(notes, { notes = it }, label = { Text(tr("Notes")) }, singleLine = true)
                if (locked) {
                    Text(tr("This customer owes money, so the name cannot change and they cannot be removed."), style = MaterialTheme.typography.bodySmall)
                } else {
                    TextButton(onClick = { if (confirmRemove) onRemove() else confirmRemove = true }) {
                        Text(if (confirmRemove) tr("Tap again to remove") else tr("Remove"), color = VendiePalette.Danger)
                    }
                }
                errorMessage?.let { Text(tr(it), color = VendiePalette.Danger) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(name, phone.ifBlank { null }, focus.ifBlank { null }, notes.ifBlank { null })
            }) { Text(tr("Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
private fun DirectoryEmptyCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VendieRadius.CardLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(VendieSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DirectoryBanner(message: String, isError: Boolean, onDismiss: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(VendieRadius.Button),
        color = if (isError) VendiePalette.DangerSoft else VendiePalette.EmeraldSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = tr(message),
                color = if (isError) VendiePalette.Danger else VendiePalette.EmeraldDark,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(if (isError) tr("Dismiss") else tr("OK"))
            }
        }
    }
}

@Composable
private fun AddDirectoryEntryDialog(
    isCustomer: Boolean,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSaveCustomer: (String, String?, String?) -> Unit,
    onSaveSupplier: (String, String?, String?, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var focus by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isCustomer) tr("New Customer") else tr("New Supplier")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("Name *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(VendieRadius.Input)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(tr("Phone (optional)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(VendieRadius.Input)
                )
                if (!isCustomer) {
                    OutlinedTextField(
                        value = focus,
                        onValueChange = { focus = it },
                        label = { Text(tr("Supply focus (optional)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(VendieRadius.Input)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr("Notes (optional)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(VendieRadius.Input)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = {
                    if (isCustomer) {
                        onSaveCustomer(name, phone.ifBlank { null }, notes.ifBlank { null })
                    } else {
                        onSaveSupplier(name, phone.ifBlank { null }, focus.ifBlank { null }, notes.ifBlank { null })
                    }
                }
            ) {
                Text(tr("Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
        }
    )
}
