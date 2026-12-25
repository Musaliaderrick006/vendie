package com.musalia.vendie.feature.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musalia.vendie.domain.model.BusinessRecord
import com.musalia.vendie.domain.model.UserRecord

@Composable
fun MoreScreen(
    user: UserRecord?,
    activeBusiness: BusinessRecord?,
    businesses: List<BusinessRecord>,
    onSelectBusiness: (String) -> Unit,
    onAddBusiness: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("More", style = MaterialTheme.typography.headlineMedium)
        user?.let { Text("${it.fullName} (${it.email})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Text("Active Businesses", style = MaterialTheme.typography.titleMedium)
        businesses.forEach { business ->
            val isCurrent = business.id == activeBusiness?.id
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (isCurrent) "${business.name} (Active)" else business.name, style = MaterialTheme.typography.titleSmall)
                    Text("${business.category} • ${business.currencyCode}", style = MaterialTheme.typography.bodySmall)
                    if (!isCurrent) OutlinedButton(onClick = { onSelectBusiness(business.id) }) { Text("Switch Business") }
                }
            }
        }
        Button(onClick = onAddBusiness, modifier = Modifier.fillMaxWidth()) { Text("Add Another Business") }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Log Out") }
    }
}