package com.musalia.vendie.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette
import com.musalia.vendie.core.ui.VendieRadius
import com.musalia.vendie.core.ui.VendieSpacing

@Composable
fun MoreSettingsScreen(
    businessName: String,
    pendingSyncCount: Int,
    onOpenDirectory: () -> Unit,
    onOpenWorkItems: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenPassport: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(VendieSpacing.Standard),
        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Md)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)) {
                Text(
                    "MORE & SETTINGS",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = VendiePalette.EmeraldPrimary
                )
                Text(businessName, style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(VendieRadius.Button),
                color = if (pendingSyncCount > 0) VendiePalette.AmberSoft else VendiePalette.EmeraldSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (pendingSyncCount > 0) "$pendingSyncCount change(s) queued for sync" else "All local records saved offline",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (pendingSyncCount > 0) VendiePalette.AmberAccent else VendiePalette.EmeraldDark,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(VendieRadius.CardLarge),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsRow("Account & Backup", "Businesses, team, backup, log out", onOpenAccount)
                    HorizontalDivider()
                    SettingsRow("Customers & Suppliers", "Manage business directory", onOpenDirectory)
                    HorizontalDivider()
                    SettingsRow("Orders, Jobs & Appointments", "Track active work items", onOpenWorkItems)
                    HorizontalDivider()
                    SettingsRow("Vendie Coach", "Deterministic insights & cashflow", onOpenCoach)
                    HorizontalDivider()
                    SettingsRow("Business Passport", "Verification & consent controls", onOpenPassport)
                    HorizontalDivider()
                    SettingsRow("Export Ledger (CSV)", "Download offline backup copy", onExportCsv)
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = VendieSpacing.Standard, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(">", style = MaterialTheme.typography.titleMedium, color = VendiePalette.EmeraldPrimary)
    }
}