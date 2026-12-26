package com.musalia.vendie.feature.activity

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.CreditAccountRecord
import com.musalia.vendie.domain.model.AdjustmentKind
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import java.util.Locale

@Composable
fun ActivityScreen(
    businessName: String,
    currencyCode: String,
    catalogItems: List<CatalogItemRecord>,
    uiState: LedgerUiState,
    onRecordSale: (
        amountMajor: String,
        paymentMethod: PaymentMethod,
        catalogItemId: String?,
        quantityText: String,
        customerName: String?,
        customerPhone: String?,
        note: String?,
        onSuccess: () -> Unit
    ) -> Unit,
    onRecordExpense: (
        amountMajor: String,
        paymentMethod: PaymentMethod,
        note: String?,
        onSuccess: () -> Unit
    ) -> Unit,
    onRecordCreditPayment: (
        accountId: String,
        amountMajor: String,
        paymentMethod: PaymentMethod,
        note: String?,
        onSuccess: () -> Unit
    ) -> Unit,
    onDismissMessages: () -> Unit,
    onRecordAdjustment: (
        entry: LedgerEntryRecord,
        kind: AdjustmentKind,
        reason: String,
        correctedAmountMajor: String?,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var showSaleDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<LedgerEntryRecord?>(null) }
    var repayTarget by remember { mutableStateOf<CreditAccountRecord?>(null) }
    val openCreditTotal = uiState.creditAccounts.sumOf { it.balanceRemainingCents }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    Text("SALES & LEDGER", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                    Text("Activity • $businessName", style = MaterialTheme.typography.headlineMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showSaleDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VendiePalette.EmeraldPrimary)
                    ) { Text("+ Record Sale") }
                    OutlinedButton(
                        onClick = { showExpenseDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("+ Expense") }
                }
            }
        }

        uiState.errorMessage?.let { msg -> item { StatusBanner(msg, isError = true, onDismiss = onDismissMessages) } }
        uiState.statusMessage?.let { msg -> item { StatusBanner(msg, isError = false, onDismiss = onDismissMessages) } }

        if (openCreditTotal > 0L || uiState.creditAccounts.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Credit Accounts", style = MaterialTheme.typography.titleMedium)
                    Surface(shape = RoundedCornerShape(999.dp), color = VendiePalette.AmberSoft) {
                        Text(
                            "${formatLedgerMoney(openCreditTotal, currencyCode)} open",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = VendiePalette.AmberAccent
                        )
                    }
                }
            }
            items(uiState.creditAccounts, key = { it.id }) { acct ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(acct.customerName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Balance: ${formatLedgerMoney(acct.balanceRemainingCents, currencyCode)} • ${acct.status.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (acct.balanceRemainingCents > 0L) {
                            OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = { repayTarget = acct }) { Text("Settle") }
                        }
                    }
                }
            }
        }

        item { Text("Recent Ledger", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp)) }

        if (uiState.entries.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("No transactions yet", style = MaterialTheme.typography.titleMedium)
                        Text("Record a sale or expense above to start tracking cashflow for $businessName.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(uiState.entries, key = { it.id }) { entry ->
            val isExpense = entry.type == LedgerEntryType.EXPENSE
            val prefix = if (isExpense) "-" else "+"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(entry.type.name.replace('_', ' '), style = MaterialTheme.typography.titleSmall)
                        Text(
                            entry.paymentMethod.name.replace('_', ' ') +
                                (entry.customerName?.let { " • $it" } ?: "") +
                                (entry.note?.let { " • $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "$prefix${formatLedgerMoney(entry.amountCents, currencyCode)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isExpense) VendiePalette.Danger else VendiePalette.EmeraldPrimary
                    )
                }
            }
        }
    }

    if (showSaleDialog) {
        RecordSaleDialog(currencyCode, catalogItems, uiState.isSaving, { showSaleDialog = false }) { amt, method, itemId, qty, cust, phone, note ->
            onRecordSale(amt, method, itemId, qty, cust, phone, note) { showSaleDialog = false }
        }
    }

    if (showExpenseDialog) {
        RecordExpenseDialog(currencyCode, uiState.isSaving, { showExpenseDialog = false }) { amt, method, note ->
            onRecordExpense(amt, method, note) { showExpenseDialog = false }
        }
    }

    repayTarget?.let { acct ->
        RepayCreditDialog(acct, currencyCode, uiState.isSaving, { repayTarget = null }) { amt, method, note ->
            onRecordCreditPayment(acct.id, amt, method, note) { repayTarget = null }
        }
    }

    adjustTarget?.let { target ->
        AdjustEntryDialog(
            entry = target,
            currencyCode = currencyCode,
            onDismiss = { adjustTarget = null },
            onSubmit = { kind, reason, correctedMajor ->
                onRecordAdjustment(target, kind, reason, correctedMajor) { adjustTarget = null }
            }
        )
    }}

@Composable
private fun RecordSaleDialog(
    currencyCode: String,
    catalogItems: List<CatalogItemRecord>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, PaymentMethod, String?, String, String?, String?, String?) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var quantity by remember { mutableStateOf("1") }
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Sale") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount ($currencyCode)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY, PaymentMethod.CREDIT).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(if (pm == PaymentMethod.MOBILE_MONEY) "M-Money" else pm.name) }
                        )
                    }
                }
                if (catalogItems.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = selectedItemId == null, onClick = { selectedItemId = null }, label = { Text("No Stock") })
                        catalogItems.take(2).forEach { item ->
                            FilterChip(
                                selected = selectedItemId == item.id,
                                onClick = {
                                    selectedItemId = item.id
                                    if (amount.isBlank()) amount = String.format(Locale.US, "%.2f", item.sellingPriceCents / 100.0)
                                },
                                label = { Text(item.name) }
                            )
                        }
                    }
                    if (selectedItemId != null) {
                        OutlinedTextField(quantity, { quantity = it }, label = { Text("Qty to deduct") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    }
                }
                if (method == PaymentMethod.CREDIT) {
                    OutlinedTextField(customer, { customer = it }, label = { Text("Customer Name *") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone (optional)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving, onClick = {
                onSubmit(amount, method, selectedItemId, quantity, customer.ifBlank { null }, phone.ifBlank { null }, note.ifBlank { null })
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun RecordExpenseDialog(
    currencyCode: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, PaymentMethod, String?) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount ($currencyCode)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY, PaymentMethod.BANK_TRANSFER).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(if (pm == PaymentMethod.MOBILE_MONEY) "M-Money" else "Bank/Cash") }
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (e.g., rent, packaging)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = { TextButton(enabled = !isSaving, onClick = { onSubmit(amount, method, note.ifBlank { null }) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun RepayCreditDialog(
    account: CreditAccountRecord,
    currencyCode: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, PaymentMethod, String?) -> Unit
) {
    var amount by remember { mutableStateOf(String.format(Locale.US, "%.2f", account.balanceRemainingCents / 100.0)) }
    var method by remember { mutableStateOf(PaymentMethod.MOBILE_MONEY) }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settle ${account.customerName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Open balance: ${formatLedgerMoney(account.balanceRemainingCents, currencyCode)}")
                OutlinedTextField(amount, { amount = it }, label = { Text("Payment ($currencyCode)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(if (pm == PaymentMethod.MOBILE_MONEY) "M-Money" else "Cash") }
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = { TextButton(enabled = !isSaving, onClick = { onSubmit(amount, method, note.ifBlank { null }) }) { Text("Apply") } },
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

@Composable
private fun AdjustEntryDialog(
    entry: LedgerEntryRecord,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSubmit: (AdjustmentKind, String, String?) -> Unit
) {
    var kind by remember { mutableStateOf(AdjustmentKind.REVERSAL) }
    var reason by remember { mutableStateOf("") }
    var correctedAmount by remember {
        mutableStateOf(String.format(Locale.US, "%.2f", entry.amountCents / 100.0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reverse or Adjust Entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Original: ${formatLedgerMoney(entry.amountCents, currencyCode)} (${entry.type.name})",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = kind == AdjustmentKind.REVERSAL,
                        onClick = { kind = AdjustmentKind.REVERSAL },
                        label = { Text("Reversal") }
                    )
                    FilterChip(
                        selected = kind == AdjustmentKind.CORRECTION,
                        onClick = { kind = AdjustmentKind.CORRECTION },
                        label = { Text("Correction") }
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                if (kind == AdjustmentKind.CORRECTION) {
                    OutlinedTextField(
                        value = correctedAmount,
                        onValueChange = { correctedAmount = it },
                        label = { Text("Corrected amount ($currencyCode)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSubmit(
                    kind,
                    reason,
                    if (kind == AdjustmentKind.CORRECTION) correctedAmount else null
                )
            }) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
private fun formatLedgerMoney(cents: Long, currencyCode: String): String {
    val major = java.math.BigDecimal(cents).movePointLeft(2).setScale(2, java.math.RoundingMode.HALF_UP)
    return " "
}
