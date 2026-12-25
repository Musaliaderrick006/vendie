package com.musalia.vendie.feature.connect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.musalia.vendie.domain.model.OpportunityMatcher
import com.musalia.vendie.domain.model.OpportunityRecord

@Composable
fun OpportunitiesScreen(
    businessCategory: String,
    opportunities: List<OpportunityRecord>,
    modifier: Modifier = Modifier
) {
    val matched = OpportunityMatcher.filterForCategory(opportunities, businessCategory)

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(VendieSpacing.Standard),
        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Md)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)) {
                Text(
                    "VENDIE CONNECT",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = VendiePalette.EmeraldPrimary
                )
                Text("Opportunities", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Filtered for: $businessCategory",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (matched.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(VendieRadius.CardLarge),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(VendieSpacing.Section),
                        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)
                    ) {
                        Text("No opportunities yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Vendie Connect will show verified supplier deals and group purchases when available for your category.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(matched, key = { it.id }) { opp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(VendieRadius.Card),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(VendieSpacing.Standard),
                        verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                opp.type.name.replace('_', ' '),
                                style = MaterialTheme.typography.labelSmall,
                                color = VendiePalette.AmberAccent,
                                fontWeight = FontWeight.Bold
                            )
                            if (opp.isVerifiedSource) {
                                Surface(shape = RoundedCornerShape(VendieRadius.Pill), color = VendiePalette.EmeraldSoft) {
                                    Text(
                                        "VERIFIED",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VendiePalette.EmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(opp.title, style = MaterialTheme.typography.titleMedium)
                        Text(opp.summary, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Provider: ${opp.providerName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}