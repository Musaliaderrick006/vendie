package com.musalia.vendie.feature.business

import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import com.musalia.vendie.domain.model.MoneyText
import java.text.DateFormat
import java.util.Date
import com.musalia.vendie.domain.model.WorkItemKind
import com.musalia.vendie.domain.model.WorkItemStatus
import com.musalia.vendie.domain.model.WorkItemTransitions

@Composable
fun WorkItemsScreen(
    businessName: String,
    uiState: WorkItemsUiState,
    onSelectKind: (WorkItemKind?) -> Unit,
    onCreate: (kind: WorkItemKind, title: String, customerName: String?, estimatedAmountCents: Long?, scheduledAtEpochMs: Long?, onSuccess: () -> Unit) -> Unit,
    onAdvanceStatus: (workItemId: String, currentStatus: WorkItemStatus) -> Unit,
    onDismissMessages: () -> Unit,
    currencyCode: String,
    onCancelItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("ORDERS & JOBS"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                    Text(businessName, style = MaterialTheme.typography.headlineMedium)
                }
                Button(onClick = { showAddDialog = true }, shape = RoundedCornerShape(12.dp)) {
                    Text(tr("+ New"))
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = uiState.selectedKind == null, onClick = { onSelectKind(null) }, label = { Text(tr("All ({0})", uiState.items.size)) })
                FilterChip(selected = uiState.selectedKind == WorkItemKind.ORDER, onClick = { onSelectKind(WorkItemKind.ORDER) }, label = { Text(tr("Orders")) })
                FilterChip(selected = uiState.selectedKind == WorkItemKind.JOB, onClick = { onSelectKind(WorkItemKind.JOB) }, label = { Text(tr("Jobs")) })
                FilterChip(selected = uiState.selectedKind == WorkItemKind.APPOINTMENT, onClick = { onSelectKind(WorkItemKind.APPOINTMENT) }, label = { Text(tr("Appointments")) })
            }
        }

        uiState.errorMessage?.let { msg -> item { WorkBanner(msg, isError = true, onDismiss = onDismissMessages) } }
        uiState.statusMessage?.let { msg -> item { WorkBanner(msg, isError = false, onDismiss = onDismissMessages) } }

        val rows = uiState.visibleItems
        if (rows.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("No work items yet"), style = MaterialTheme.typography.titleMedium)
                        Text(tr("Track customer orders, repair jobs, or salon appointments for {0}.", businessName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(rows, key = { it.id }) { item ->
                val actionText = WorkItemTransitions.actionLabel(item.status)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${tr(item.kind.name)} · ${tr(item.status.name.replace('_', ' '))}", style = MaterialTheme.typography.labelSmall, color = VendiePalette.AmberAccent, fontWeight = FontWeight.Bold)
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            item.customerName?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = VendiePalette.EmeraldPrimary) }
                            item.estimatedAmountCents?.let { Text(MoneyText.format(it, currencyCode), style = MaterialTheme.typography.bodySmall) }
                            item.scheduledAtEpochMs?.let {
                                Text(tr("Due {0}", DateFormat.getDateInstance().format(Date(it))), style = MaterialTheme.typography.bodySmall)
                            }
                            if (actionText != null) {
                                TextButton(onClick = { onCancelItem(item.id) }) { Text(tr("Cancel"), color = VendiePalette.Danger) }
                            }
                        }
                        if (actionText != null) {
                            OutlinedButton(onClick = { onAdvanceStatus(item.id, item.status) }, shape = RoundedCornerShape(10.dp)) {
                                Text(actionText)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddWorkItemDialog(uiState.isSaving, { showAddDialog = false }) { kind, title, customer, amountCents, dueAt ->
            onCreate(kind, title, customer, amountCents, dueAt) { showAddDialog = false }
        }
    }
}

@Composable
private fun AddWorkItemDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (WorkItemKind, String, String?, Long?, Long?) -> Unit
) {
    var selectedKind by remember { mutableStateOf(WorkItemKind.ORDER) }
    var title by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var daysText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("New Work Item")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WorkItemKind.entries.forEach { kind ->
                        FilterChip(selected = selectedKind == kind, onClick = { selectedKind = kind }, label = { Text(tr(kind.name.lowercase().replaceFirstChar { it.uppercase() })) })
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text(tr("Title *")) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(customer, { customer = it }, label = { Text(tr("Customer (optional)")) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(amountText, { amountText = it }, label = { Text(tr("Estimate (optional)")) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(daysText, { daysText = it }, label = { Text(tr("Due in how many days? (0 = today)")) }, singleLine = true, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving, onClick = {
                val cents = MoneyText.parseCents(amountText)
                val dueAt = daysText.trim().toIntOrNull()?.takeIf { it in 0..3650 }
                    ?.let { System.currentTimeMillis() + it * 86_400_000L }
                onSubmit(selectedKind, title, customer.ifBlank { null }, cents, dueAt)
            }) { Text(tr("Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
private fun WorkBanner(message: String, isError: Boolean, onDismiss: () -> Unit) {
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
