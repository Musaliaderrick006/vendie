package com.musalia.vendie.feature.onboarding

import com.musalia.vendie.domain.model.IndustryPackType
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette

@Composable
fun CreateBusinessScreen(
    uiState: OnboardingUiState,
    onCreate: (String, String, String?, String, String, String?) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Retail & Kiosk") }
    var description by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("Kenya") }
    var currencyCode by remember { mutableStateOf("KES") }
    var locationLabel by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(tr("ONBOARDING"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
            Text(tr("Set up your business"), style = MaterialTheme.typography.headlineMedium)
            Text(
                tr("Every catalog item, sale, expense, and credit balance stays strictly scoped to this business."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.errorMessage?.let {
                        Surface(shape = RoundedCornerShape(12.dp), color = VendiePalette.DangerSoft, modifier = Modifier.fillMaxWidth()) {
                            Text(tr(it), modifier = Modifier.padding(12.dp), color = VendiePalette.Danger, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedTextField(name, { name = it }, label = { Text(tr("Business Name")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Text(tr("What kind of business?"), style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IndustryPackType.entries.forEach { pack ->
                            FilterChip(selected = category == pack.label, onClick = { category = pack.label }, label = { Text(tr(pack.label)) })
                        }
                    }
                    OutlinedTextField(category, { category = it }, label = { Text(tr("Category")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(country, { country = it }, label = { Text(tr("Country")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(currencyCode, { currencyCode = it }, label = { Text(tr("Currency Code")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(locationLabel, { locationLabel = it }, label = { Text(tr("Location / Market (optional)")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text(tr("Description (optional)")) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onCreate(name, category, description.ifBlank { null }, country, currencyCode, locationLabel.ifBlank { null }) },
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (uiState.isSaving) tr("Saving...") else tr("Create Business")) }
                    if (onCancel != null) {
                        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) { Text(tr("Cancel")) }
                    }
                }
            }
        }
    }
}
