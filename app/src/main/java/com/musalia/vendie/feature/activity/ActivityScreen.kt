package com.musalia.vendie.feature.activity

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
import androidx.compose.material3.FilterChip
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
import com.musalia.vendie.domain.model.CreditAccountRecord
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
    modifier: Modifier = Modifier
) {
    var showSaleDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var repayTarget by remember { mutableStateOf<CreditAccountRecord?>(null) }

    val openCreditTotal = uiState.creditAccounts.sumOf { it.balanceRemainingCents }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Activity • $businessName", style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showSaleDialog = true }, modifier = Modifier.weight(1f)) { Text("+ Sale") }
                    OutlinedButton(onClick = { showExpenseDialog = true }, modifier = Modifier.weight(1f)) { Text("+ Expense") }
                }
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

        if (openCreditTotal > 0L || uiState.creditAccounts.isNotEmpty()) {
            item {
                Text(
                    "Credit Accounts (${formatMoney(openCreditTotal, currencyCode)} open)",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(uiState.creditAccounts, key = { it.id }) { acct ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(acct.customerName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Balance: ${formatMoney(acct.balanceRemainingCents, currencyCode)} • ${acct.status.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (acct.balanceRemainingCents > 0L) {
                            OutlinedButton(onClick = { repayTarget = acct }) { Text("Settle") }
                        }
                    }
                }
            }
        }

        item {
            Text("Recent Ledger", style = MaterialTheme.typography.titleMedium)
        }

        if (uiState.entries.isEmpty()) {
            item {
                Text(
                    "No transactions recorded yet for $businessName.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(uiState.entries, key = { it.id }) { entry ->
            val prefix = when (entry.type) {
                LedgerEntryType.SALE, LedgerEntryType.CREDIT_PAYMENT -> "+"
                LedgerEntryType.EXPENSE -> "-"
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(entry.type.name.replace('_', ' '), style = MaterialTheme.typography.titleSmall)
                        Text("$prefix${formatMoney(entry.amountCents, currencyCode)}", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        entry.paymentMethod.name +
                            (entry.customerName?.let { " • $it" } ?: "") +
                            (entry.note?.let { " • $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showSaleDialog) {
        RecordSaleDialog(
            currencyCode = currencyCode,
            catalogItems = catalogItems,
            isSaving = uiState.isSaving,
            onDismiss = { showSaleDialog = false },
            onSubmit = { amt, method, itemId, qty, cust, phone, note ->
                onRecordSale(amt, method, itemId, qty, cust, phone, note) { showSaleDialog = false }
            }
        )
    }

    if (showExpenseDialog) {
        RecordExpenseDialog(
            currencyCode = currencyCode,
            isSaving = uiState.isSaving,
            onDismiss = { showExpenseDialog = false },
            onSubmit = { amt, method, note ->
                onRecordExpense(amt, method, note) { showExpenseDialog = false }
            }
        )
    }

    repayTarget?.let { acct ->
        RepayCreditDialog(
            account = acct,
            currencyCode = currencyCode,
            isSaving = uiState.isSaving,
            onDismiss = { repayTarget = null },
            onSubmit = { amt, method, note ->
                onRecordCreditPayment(acct.id, amt, method, note) { repayTarget = null }
            }
        )
    }
}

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
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount ($currencyCode)") }, singleLine = true)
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
                        FilterChip(
                            selected = selectedItemId == null,
                            onClick = { selectedItemId = null },
                            label = { Text("No Stock") }
                        )
                        catalogItems.take(2).forEach { item ->
                            FilterChip(
                                selected = selectedItemId == item.id,
                                onClick = {
                                    selectedItemId = item.id
                                    if (amount.isBlank()) {
                                        amount = String.format(Locale.US, "%.2f", item.sellingPriceCents / 100.0)
                                    }
                                },
                                label = { Text(item.name) }
                            )
                        }
                    }
                    if (selectedItemId != null) {
                        OutlinedTextField(quantity, { quantity = it }, label = { Text("Qty to deduct") }, singleLine = true)
                    }
                }
                if (method == PaymentMethod.CREDIT) {
                    OutlinedTextField(customer, { customer = it }, label = { Text("Customer Name *") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone (optional)") }, singleLine = true)
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = {
                    onSubmit(
                        amount,
                        method,
                        selectedItemId,
                        quantity,
                        customer.ifBlank { null },
                        phone.ifBlank { null },
                        note.ifBlank { null }
                    )
                }
            ) { Text("Save") }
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
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount ($currencyCode)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY, PaymentMethod.BANK_TRANSFER).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(if (pm == PaymentMethod.MOBILE_MONEY) "M-Money" else "Bank/Cash") }
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (e.g., rent, packaging)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = { onSubmit(amount, method, note.ifBlank { null }) }
            ) { Text("Save") }
        },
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
    var amount by remember {
        mutableStateOf(String.format(Locale.US, "%.2f", account.balanceRemainingCents / 100.0))
    }
    var method by remember { mutableStateOf(PaymentMethod.MOBILE_MONEY) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settle ${account.customerName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Open balance: ${formatMoney(account.balanceRemainingCents, currencyCode)}")
                OutlinedTextField(amount, { amount = it }, label = { Text("Payment ($currencyCode)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(if (pm == PaymentMethod.MOBILE_MONEY) "M-Money" else "Cash") }
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = { onSubmit(amount, method, note.ifBlank { null }) }
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun formatMoney(cents: Long, currencyCode: String): String =
    String.format(Locale.US, "%s %,.2f", currencyCode, cents / 100.0)