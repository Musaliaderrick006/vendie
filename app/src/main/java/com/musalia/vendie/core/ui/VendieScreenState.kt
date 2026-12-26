package com.musalia.vendie.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

sealed interface VendieScreenState {
    data object Initial : VendieScreenState
    data class Loading(val message: String = "Loading...") : VendieScreenState
    data object Content : VendieScreenState
    data class Empty(val title: String, val description: String, val actionLabel: String? = null) : VendieScreenState
    data class Error(val message: String, val retryLabel: String = "Retry") : VendieScreenState
    data class Offline(val pendingSyncCount: Int) : VendieScreenState
    data class SyncPending(val count: Int) : VendieScreenState
    data class PermissionDenied(val requiredPermission: String) : VendieScreenState
    data class Success(val message: String) : VendieScreenState
    data class Validation(val field: String, val message: String) : VendieScreenState
}

@Composable
fun VendieStateBanner(
    state: VendieScreenState,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when (state) {
        is VendieScreenState.Initial, VendieScreenState.Content -> Unit
        is VendieScreenState.Loading -> VendieLoadingState(label = state.message, modifier = modifier)
        is VendieScreenState.Empty -> VendieEmptyState(
            title = state.title,
            description = state.description,
            actionLabel = state.actionLabel,
            onAction = onAction,
            modifier = modifier
        )
        is VendieScreenState.Offline -> VendieOfflineBanner(pendingSyncCount = state.pendingSyncCount, modifier = modifier)
        is VendieScreenState.SyncPending -> VendieOfflineBanner(pendingSyncCount = state.count, modifier = modifier)
        is VendieScreenState.Error -> Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(VendieRadius.Button),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(VendieSpacing.Standard), verticalArrangement = Arrangement.spacedBy(VendieSpacing.Xs)) {
                Text(state.message, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
            }
        }
        is VendieScreenState.PermissionDenied -> Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(VendieRadius.Button),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "Permission required: ${state.requiredPermission}",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(VendieSpacing.Standard)
            )
        }
        is VendieScreenState.Success -> Surface(
            color = VendiePalette.EmeraldSoft,
            shape = RoundedCornerShape(VendieRadius.Button),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = state.message,
                color = VendiePalette.EmeraldDark,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(VendieSpacing.Standard)
            )
        }
        is VendieScreenState.Validation -> Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(VendieRadius.Button),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "${state.field}: ${state.message}",
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(VendieSpacing.Standard)
            )
        }
    }
}