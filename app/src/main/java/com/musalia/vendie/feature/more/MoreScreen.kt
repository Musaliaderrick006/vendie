package com.musalia.vendie.feature.more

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
import com.musalia.vendie.domain.model.BusinessMemberDetail
import com.musalia.vendie.domain.model.BusinessRecord
import com.musalia.vendie.domain.model.BusinessRole
import com.musalia.vendie.domain.model.UserRecord

@Composable
fun MoreScreen(
    user: UserRecord?,
    activeBusiness: BusinessRecord?,
    businesses: List<BusinessRecord>,
    teamUiState: TeamUiState,
    onSelectBusiness: (String) -> Unit,
    onAddBusiness: () -> Unit,
    onAddMember: (email: String, role: BusinessRole, onSuccess: () -> Unit) -> Unit,
    onUpdateMemberRole: (BusinessMemberDetail, BusinessRole) -> Unit,
    onRemoveMember: (BusinessMemberDetail) -> Unit,
    onDismissTeamMessages: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddMemberDialog by remember { mutableStateOf(false) }
    val assignableRoles = remember { BusinessRole.entries.filter { it != BusinessRole.OWNER } }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("More", style = MaterialTheme.typography.headlineMedium)
                user?.let {
                    Text("${it.fullName} (${it.email})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item { Text("Active Businesses", style = MaterialTheme.typography.titleMedium) }
        items(businesses, key = { it.id }) { business ->
            val isCurrent = business.id == activeBusiness?.id
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (isCurrent) "${business.name} (Active)" else business.name, style = MaterialTheme.typography.titleSmall)
                    Text("${business.category} • ${business.currencyCode}", style = MaterialTheme.typography.bodySmall)
                    if (!isCurrent) OutlinedButton(onClick = { onSelectBusiness(business.id) }) { Text("Switch Business") }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Team & Roles", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { showAddMemberDialog = true }) { Text("+ Add Member") }
            }
        }

        teamUiState.errorMessage?.let { msg ->
            item {
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(msg, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                        TextButton(onClick = onDismissTeamMessages) { Text("Dismiss") }
                    }
                }
            }
        }

        teamUiState.statusMessage?.let { msg ->
            item {
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(msg, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        TextButton(onClick = onDismissTeamMessages) { Text("OK") }
                    }
                }
            }
        }

        items(teamUiState.members, key = { it.membershipId }) { member ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                            Text(member.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(member.role.name, style = MaterialTheme.typography.labelMedium)
                    }
                    if (member.role != BusinessRole.OWNER) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            assignableRoles.forEach { role ->
                                FilterChip(
                                    selected = member.role == role,
                                    onClick = { if (member.role != role) onUpdateMemberRole(member, role) },
                                    label = { Text(role.name) }
                                )
                            }
                            TextButton(onClick = { onRemoveMember(member) }) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAddBusiness, modifier = Modifier.fillMaxWidth()) { Text("Add Another Business") }
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Log Out") }
            }
        }
    }

    if (showAddMemberDialog) {
        var email by remember { mutableStateOf("") }
        var selectedRole by remember { mutableStateOf(assignableRoles.first()) }
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = { Text("Add Team Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Add an existing local Vendie account by email.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(email, { email = it }, label = { Text("Member Email") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        assignableRoles.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text(role.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !teamUiState.isBusy,
                    onClick = { onAddMember(email, selectedRole) { showAddMemberDialog = false } }
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddMemberDialog = false }) { Text("Cancel") } }
        )
    }
}