package com.musalia.vendie.feature.business

import com.musalia.vendie.domain.model.WorkItemKind
import com.musalia.vendie.domain.model.WorkItemRecord

data class WorkItemsUiState(
    val selectedKind: WorkItemKind? = null,
    val items: List<WorkItemRecord> = emptyList(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
) {
    val visibleItems: List<WorkItemRecord>
        get() = if (selectedKind == null) items else items.filter { it.kind == selectedKind }
}