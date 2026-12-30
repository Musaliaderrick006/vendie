package com.musalia.vendie.feature.more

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
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("WORKSPACE", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
                Text("Your account", style = MaterialTheme.typography.headlineMedium)
            }
        }

        user?.let { u ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(u.fullName, style = MaterialTheme.typography.titleMedium)
                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item { Text("Active Businesses", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp)) }
        items(businesses, key = { it.id }) { business ->
            val isCurrent = business.id == activeBusiness?.id
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(business.name, style = MaterialTheme.typography.titleSmall)
                        Text("${business.category} • ${business.currencyCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isCurrent) {
                        Surface(shape = RoundedCornerShape(999.dp), color = VendiePalette.EmeraldSoft) {
                            Text("Active", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = VendiePalette.EmeraldDark)
                        }
                    } else {
                        OutlinedButton(shape = RoundedCornerShape(10.dp), onClick = { onSelectBusiness(business.id) }) { Text("Switch") }
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Team & Roles", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { showAddMemberDialog = true }) { Text("+ Add Member") }
            }
        }

        teamUiState.errorMessage?.let { msg -> item { StatusBanner(msg, isError = true, onDismiss = onDismissTeamMessages) } }
        teamUiState.statusMessage?.let { msg -> item { StatusBanner(msg, isError = false, onDismiss = onDismissTeamMessages) } }

        items(teamUiState.members, key = { it.membershipId }) { member ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(member.fullName, style = MaterialTheme.typography.titleSmall)
                            Text(member.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(999.dp), color = if (member.role == BusinessRole.OWNER) VendiePalette.AmberSoft else VendiePalette.EmeraldSoft) {
                            Text(
                                member.role.name,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (member.role == BusinessRole.OWNER) VendiePalette.AmberAccent else VendiePalette.EmeraldDark
                            )
                        }
                    }
                    if (member.role != BusinessRole.OWNER) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            assignableRoles.forEach { role ->
                                FilterChip(
                                    selected = member.role == role,
                                    onClick = { if (member.role != role) onUpdateMemberRole(member, role) },
                                    label = { Text(role.name) }
                                )
                            }
                            TextButton(onClick = { onRemoveMember(member) }) {
                                Text("Remove", color = VendiePalette.Danger)
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                Button(onClick = onAddBusiness, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Add Another Business")
                }
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Log Out")
                }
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
                    Text("Add an existing local Vendie account by email.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(email, { email = it }, label = { Text("Member Email") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        assignableRoles.forEach { role ->
                            FilterChip(selected = selectedRole == role, onClick = { selectedRole = role }, label = { Text(role.name) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = !teamUiState.isBusy, onClick = { onAddMember(email, selectedRole) { showAddMemberDialog = false } }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddMemberDialog = false }) { Text("Cancel") } }
        )
    }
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