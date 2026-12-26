package com.musalia.vendie.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.musalia.vendie.domain.model.AuthSecurityPolicies
import com.musalia.vendie.domain.model.DataDeletionPlan
import com.musalia.vendie.domain.model.PasswordResetRequest
import com.musalia.vendie.domain.model.PaymentLeg
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.SplitPaymentDraft
import com.musalia.vendie.domain.model.SplitPaymentSummary

@Composable
fun PasswordRecoveryDialog(
    onDismiss: () -> Unit,
    onValidated: (PasswordResetRequest) -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recover Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                Text(
                    "Enter your account identifier, 6+ character recovery code, and a new password.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it; error = null },
                    label = { Text("Email or phone") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = recoveryCode,
                    onValueChange = { recoveryCode = it; error = null },
                    label = { Text("Recovery code") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; error = null },
                    label = { Text("New password (8+ chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val req = PasswordResetRequest(identifier.trim(), recoveryCode.trim(), newPassword)
                val result = AuthSecurityPolicies.validatePasswordReset(req)
                if (result.isSuccess) {
                    onValidated(req)
                } else {
                    error = result.exceptionOrNull()?.message
                }
            }) { Text("Reset Password") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SplitPaymentDialog(
    totalDueCents: Long,
    currencyCode: String,
    onDismiss: () -> Unit,
    onConfirm: (List<PaymentLeg>, SplitPaymentSummary) -> Unit
) {
    var cashInput by remember { mutableStateOf("") }
    var mpesaInput by remember { mutableStateOf("") }
    var mpesaRef by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Split Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                Text(
                    "Total due: $currencyCode ${"%.2f".format(totalDueCents / 100.0)}. Manual M-Pesa entries are recorded locally and are not auto-verified.",
                    style = MaterialTheme.typography.bodySmall
                )
                VendieAmountField(
                    value = cashInput,
                    onValueChange = { cashInput = it; error = null },
                    label = "Cash amount",
                    currencyCode = currencyCode
                )
                VendieAmountField(
                    value = mpesaInput,
                    onValueChange = { mpesaInput = it; error = null },
                    label = "M-Pesa amount",
                    currencyCode = currencyCode
                )
                OutlinedTextField(
                    value = mpesaRef,
                    onValueChange = { mpesaRef = it },
                    label = { Text("M-Pesa reference (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val legs = buildList {
                    val cashCents = ((cashInput.toDoubleOrNull() ?: 0.0) * 100.0).toLong()
                    val mpesaCents = ((mpesaInput.toDoubleOrNull() ?: 0.0) * 100.0).toLong()
                    if (cashCents > 0L) add(PaymentLeg(PaymentMethod.CASH, cashCents))
                    if (mpesaCents > 0L) add(PaymentLeg(PaymentMethod.MOBILE_MONEY, mpesaCents, mpesaRef.trim().ifBlank { null }))
                }
                val result = SplitPaymentDraft.summarize(totalDueCents, legs)
                if (result.isSuccess) {
                    onConfirm(legs, result.getOrThrow())
                } else {
                    error = result.exceptionOrNull()?.message
                }
            }) { Text("Confirm Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DataDeletionDialog(
    businessId: String,
    hasExportedBackup: Boolean,
    onDismiss: () -> Unit,
    onConfirmed: (DataDeletionPlan) -> Unit
) {
    var ownerConfirmed by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Business Data") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)) {
                Text(
                    if (hasExportedBackup) {
                        "Backup exported. Confirming will queue deletion for this business."
                    } else {
                        "Export a CSV backup first before requesting deletion."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = ownerConfirmed,
                        onCheckedChange = { ownerConfirmed = it; error = null }
                    )
                    Text("I am the owner and understand this action.", style = MaterialTheme.typography.bodySmall)
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val plan = DataDeletionPlan(
                    businessId = businessId,
                    exportedBackupFirst = hasExportedBackup,
                    confirmedByOwner = ownerConfirmed
                )
                val result = AuthSecurityPolicies.validateDeletionPlan(plan)
                if (result.isSuccess) {
                    onConfirmed(result.getOrThrow())
                } else {
                    error = result.exceptionOrNull()?.message
                }
            }) { Text("Request Deletion") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}