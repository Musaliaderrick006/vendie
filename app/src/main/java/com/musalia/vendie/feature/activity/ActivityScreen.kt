package com.musalia.vendie.feature.activity

import com.musalia.vendie.domain.model.ReceiptTextFormatter
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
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
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.LedgerReversal
import com.musalia.vendie.domain.model.MoneyText
import com.musalia.vendie.domain.model.SaleForm
import com.musalia.vendie.domain.model.PaymentMethod
import java.util.Locale

@Composable
fun ActivityScreen(
    businessName: String,
    currencyCode: String,
    catalogItems: List<CatalogItemRecord>,
    uiState: LedgerUiState,
    onRecordSale: (form: SaleForm, onSuccess: () -> Unit) -> Unit,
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
    onCancelEntry: (entryId: String, reason: String, onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
                    Text(tr("SALES & LEDGER"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                    Text(tr("Activity • {0}", businessName), style = MaterialTheme.typography.headlineMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showSaleDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VendiePalette.EmeraldPrimary)
                    ) { Text(tr("+ Record Sale")) }
                    OutlinedButton(
                        onClick = { showExpenseDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(tr("+ Expense")) }
                }
            }
        }

        uiState.errorMessage?.let { msg -> item { StatusBanner(msg, isError = true, onDismiss = onDismissMessages) } }
        uiState.statusMessage?.let { msg -> item { StatusBanner(msg, isError = false, onDismiss = onDismissMessages) } }

        if (openCreditTotal > 0L || uiState.creditAccounts.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Credit Accounts"), style = MaterialTheme.typography.titleMedium)
                    Surface(shape = RoundedCornerShape(999.dp), color = VendiePalette.AmberSoft) {
                        Text(
                            tr("{0} open", formatLedgerMoney(openCreditTotal, currencyCode)),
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
                                tr("Balance: {0} • {1}", formatLedgerMoney(acct.balanceRemainingCents, currencyCode), tr(acct.status.name)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (acct.balanceRemainingCents > 0L) {
                            OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = { repayTarget = acct }) { Text(tr("Settle")) }
                        }
                    }
                }
            }
        }

        item { Text(tr("Recent Ledger"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp)) }

        if (uiState.entries.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("No transactions yet"), style = MaterialTheme.typography.titleMedium)
                        Text(tr("Record a sale or expense above to start tracking cashflow for {0}.", businessName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(uiState.entries, key = { it.id }) { entry ->
            val isExpense = entry.type == LedgerEntryType.EXPENSE
            val prefix = when {
                entry.amountCents < 0L -> ""
                isExpense -> "-"
                else -> "+"
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(entry.type.name.replace('_', ' ')), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr(entry.paymentMethod.name.replace('_', ' ')) +
                                (entry.customerName?.let { " • $it" } ?: "") +
                                (LedgerReversal.displayNote(entry.note)?.let { " • ${tr(it)}" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "$prefix${formatLedgerMoney(entry.amountCents, currencyCode)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isExpense || entry.amountCents < 0L) VendiePalette.Danger else VendiePalette.EmeraldPrimary
                    )
                }
                if (LedgerReversal.canCancel(uiState.entries, entry)) {
                    Row(Modifier.padding(horizontal = 8.dp)) {
                        TextButton(onClick = { onDismissMessages(); adjustTarget = entry }) { Text(tr("Cancel")) }
                        if (entry.type == LedgerEntryType.SALE) {
                            TextButton(onClick = {
                                val legs = LedgerReversal.group(uiState.entries, entry)
                                val itemName = catalogItems.firstOrNull { it.id == entry.catalogItemId }?.name
                                val send = Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(
                                        Intent.EXTRA_TEXT,
                                        ReceiptTextFormatter.formatSale(businessName, currencyCode, legs, itemName)
                                    )
                                context.startActivity(Intent.createChooser(send, tr("Share receipt")))
                            }) { Text(tr("Share receipt")) }
                        }
                    }
                }
            }
        }
    }

    if (showSaleDialog) {
        RecordSaleDialog(
            currencyCode = currencyCode,
            catalogItems = catalogItems.filter { it.isActive },
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { showSaleDialog = false; onDismissMessages() }
        ) { form -> onRecordSale(form) { showSaleDialog = false } }
    }

    if (showExpenseDialog) {
        RecordExpenseDialog(currencyCode, uiState.isSaving, uiState.errorMessage, { showExpenseDialog = false; onDismissMessages() }) { amt, method, note ->
            onRecordExpense(amt, method, note) { showExpenseDialog = false }
        }
    }

    repayTarget?.let { acct ->
        RepayCreditDialog(acct, currencyCode, uiState.isSaving, uiState.errorMessage, { repayTarget = null; onDismissMessages() }) { amt, method, note ->
            onRecordCreditPayment(acct.id, amt, method, note) { repayTarget = null }
        }
    }

    adjustTarget?.let { target ->
        CancelEntryDialog(
            amountText = formatLedgerMoney(
                LedgerReversal.group(uiState.entries, target).sumOf { it.amountCents },
                currencyCode
            ),
            isSale = target.type == LedgerEntryType.SALE,
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onDismiss = { adjustTarget = null; onDismissMessages() }
        ) { reason -> onCancelEntry(target.id, reason) { adjustTarget = null } }
    }
}

@Composable
private fun RecordSaleDialog(
    currencyCode: String,
    catalogItems: List<CatalogItemRecord>,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (SaleForm) -> Unit
) {
    var total by remember { mutableStateOf("") }
    var cash by remember { mutableStateOf("") }
    var mpesa by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<CatalogItemRecord?>(null) }
    var quantity by remember { mutableStateOf("1") }
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    fun priceFor(item: CatalogItemRecord?, qtyText: String) {
        val qty = qtyText.trim().toDoubleOrNull()
        if (item != null && qty != null && qty > 0.0) {
            total = MoneyText.plain(Math.round(item.sellingPriceCents * qty))
        }
    }

    val totalCents = MoneyText.parseCents(total) ?: 0L
    val paidCents = listOf(cash, mpesa, bank).sumOf { MoneyText.parseCents(it) ?: 0L }
    val unpaidCents = (totalCents - paidCents).coerceAtLeast(0L)
    val changeCents = (paidCents - totalCents).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Record Sale")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (catalogItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = selectedItem == null, onClick = { selectedItem = null }, label = { Text(tr("No Stock")) })
                        catalogItems.forEach { item ->
                            FilterChip(
                                selected = selectedItem?.id == item.id,
                                onClick = { selectedItem = item; priceFor(item, quantity) },
                                label = { Text(item.name) }
                            )
                        }
                    }
                    if (selectedItem != null) {
                        SaleField(quantity, { quantity = it; priceFor(selectedItem, it) }, "Quantity", KeyboardType.Decimal)
                    }
                }
                SaleField(total, { total = it }, tr("Sale total ({0})", currencyCode), KeyboardType.Decimal)
                Text(tr("Amount paid now"), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { cash = total; mpesa = ""; bank = "" }) { Text(tr("All cash")) }
                    OutlinedButton(onClick = { mpesa = total; cash = ""; bank = "" }) { Text(tr("All M-Pesa")) }
                }
                SaleField(cash, { cash = it }, tr("Cash"), KeyboardType.Decimal)
                SaleField(mpesa, { mpesa = it }, "M-Pesa (recorded manually)", KeyboardType.Decimal)
                if (mpesa.isNotBlank()) {
                    SaleField(reference, { reference = it }, "M-Pesa reference (optional)", KeyboardType.Text)
                }
                SaleField(bank, { bank = it }, tr("Bank"), KeyboardType.Decimal)
                if (unpaidCents > 0L) {
                    Text(tr("Unpaid (Madeni): {0}", MoneyText.format(unpaidCents, currencyCode)), color = VendiePalette.AmberAccent)
                    SaleField(customer, { customer = it }, "Customer name *", KeyboardType.Text)
                    SaleField(phone, { phone = it }, "Phone (optional)", KeyboardType.Phone)
                }
                if (changeCents > 0L) {
                    Text(tr("Change to give: {0}", MoneyText.format(changeCents, currencyCode)))
                }
                SaleField(note, { note = it }, tr("Note (optional)"), KeyboardType.Text)
                errorMessage?.let { Text(tr(it), color = VendiePalette.Danger) }
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving && totalCents > 0L, onClick = {
                onSubmit(
                    SaleForm(
                        total = total,
                        cash = cash,
                        mpesa = mpesa,
                        bank = bank,
                        mpesaReference = reference,
                        catalogItemId = selectedItem?.id,
                        quantity = quantity,
                        customerName = if (unpaidCents > 0L) customer else "",
                        customerPhone = if (unpaidCents > 0L) phone else "",
                        note = note
                    )
                )
            }) { Text(tr("Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
private fun SaleField(value: String, onChange: (String) -> Unit, label: String, keyboard: KeyboardType) {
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
private fun RecordExpenseDialog(
    currencyCode: String,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (String, PaymentMethod, String?) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Record Expense")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(amount, { amount = it }, label = { Text(tr("Amount ({0})", currencyCode)) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY, PaymentMethod.BANK_TRANSFER).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = {
                                Text(
                                    when (pm) {
                                        PaymentMethod.MOBILE_MONEY -> "M-Pesa"
                                        PaymentMethod.BANK_TRANSFER -> tr("Bank")
                                        else -> tr("Cash")
                                    }
                                )
                            }
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text(tr("Note (e.g., rent, packaging)")) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                errorMessage?.let { Text(tr(it), color = VendiePalette.Danger) }
            }
        },
        confirmButton = { TextButton(enabled = !isSaving, onClick = { onSubmit(amount, method, note.ifBlank { null }) }) { Text(tr("Save")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
private fun RepayCreditDialog(
    account: CreditAccountRecord,
    currencyCode: String,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (String, PaymentMethod, String?) -> Unit
) {
    var amount by remember { mutableStateOf(String.format(Locale.US, "%.2f", account.balanceRemainingCents / 100.0)) }
    var method by remember { mutableStateOf(PaymentMethod.MOBILE_MONEY) }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Settle {0}", account.customerName)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Open balance: {0}", formatLedgerMoney(account.balanceRemainingCents, currencyCode)))
                OutlinedTextField(amount, { amount = it }, label = { Text(tr("Payment ({0})", currencyCode)) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.MOBILE_MONEY).forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(if (pm == PaymentMethod.MOBILE_MONEY) "M-Pesa" else tr("Cash")) }
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text(tr("Note (optional)")) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                errorMessage?.let { Text(tr(it), color = VendiePalette.Danger) }
            }
        },
        confirmButton = { TextButton(enabled = !isSaving, onClick = { onSubmit(amount, method, note.ifBlank { null }) }) { Text(tr("Apply")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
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

@Composable
private fun CancelEntryDialog(
    amountText: String,
    isSale: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isSale) tr("Cancel this sale?") else tr("Cancel this expense?")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("{0} will be reversed. The original stays in your history.", amountText))
                SaleField(reason, { reason = it }, "Reason *", KeyboardType.Text)
                errorMessage?.let { Text(tr(it), color = VendiePalette.Danger) }
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving && reason.isNotBlank(), onClick = { onSubmit(reason) }) { Text(tr("Cancel it")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Keep it")) } }
    )
}

private fun formatLedgerMoney(cents: Long, currencyCode: String): String =
    MoneyText.format(cents, currencyCode)
