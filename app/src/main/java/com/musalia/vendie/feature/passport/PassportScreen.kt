package com.musalia.vendie.feature.passport

import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette
import com.musalia.vendie.core.ui.VendieRadius
import com.musalia.vendie.core.ui.VendieSpacing
import com.musalia.vendie.domain.model.VerificationState

@Composable
fun PassportScreen(
    uiState: PassportUiState,
    onToggleLocation: (Boolean) -> Unit,
    onToggleHistory: (Boolean) -> Unit,
    onTogglePerformance: (Boolean) -> Unit,
    onToggleContact: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = uiState.passport
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(VendieSpacing.Standard),
        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Md)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)) {
                Text(
                    tr("BUSINESS PASSPORT"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = VendiePalette.EmeraldPrimary
                )
                Text(p.displayName, style = MaterialTheme.typography.headlineMedium)
                Text(
                    p.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(VendieRadius.Button),
                color = VendiePalette.EmeraldSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    tr("Private by default. Nothing in your Business Passport is shared without your explicit consent."),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = VendiePalette.EmeraldDark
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
                Column(
                    modifier = Modifier.padding(VendieSpacing.Standard),
                    verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)
                ) {
                    Text(tr("Verification Status"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    VerificationRow("Identity verification", p.identityVerification)
                    VerificationRow("Business activity verification", p.activityVerification)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Performance indicators eligible"), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (p.performanceIndicatorEligible) tr("YES") else tr("NO"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (p.performanceIndicatorEligible) VendiePalette.EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(VendieRadius.CardLarge),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(VendieSpacing.Standard),
                    verticalArrangement = Arrangement.spacedBy(VendieSpacing.Sm)
                ) {
                    Text(tr("Sharing & Consent"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    ConsentToggleRow("Share business location", p.consent.shareLocation, onToggleLocation)
                    ConsentToggleRow("Share operating history", p.consent.shareOperatingHistory, onToggleHistory)
                    ConsentToggleRow("Share performance indicators", p.consent.sharePerformanceIndicators, onTogglePerformance)
                    ConsentToggleRow("Share contact details", p.consent.shareContactDetails, onToggleContact)
                }
            }
        }
    }
}

@Composable
private fun VerificationRow(label: String, state: VerificationState) {
    val bg = when (state) {
        VerificationState.VERIFIED -> VendiePalette.EmeraldSoft
        VerificationState.PENDING -> VendiePalette.AmberSoft
        VerificationState.UNVERIFIED -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (state) {
        VerificationState.VERIFIED -> VendiePalette.EmeraldDark
        VerificationState.PENDING -> VendiePalette.AmberAccent
        VerificationState.UNVERIFIED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(tr(label), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(VendieRadius.Pill), color = bg) {
            Text(
                tr(state.name),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ConsentToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(tr(label), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}