package com.musalia.vendie.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Set Up Your Business", style = MaterialTheme.typography.headlineMedium)
        Text("Every record in Vendie stays strictly scoped to the business you select.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(name, { name = it }, label = { Text("Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(country, { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(currencyCode, { currencyCode = it }, label = { Text("Currency Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(locationLabel, { locationLabel = it }, label = { Text("Location / Market (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(description, { description = it }, label = { Text("Description (optional)") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onCreate(name, category, description.ifBlank { null }, country, currencyCode, locationLabel.ifBlank { null }) }, enabled = !uiState.isSaving, modifier = Modifier.fillMaxWidth()) {
            Text(if (uiState.isSaving) "Saving..." else "Create Business")
        }
        if (onCancel != null) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }
}