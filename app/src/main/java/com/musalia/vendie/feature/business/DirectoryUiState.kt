package com.musalia.vendie.feature.business

import com.musalia.vendie.domain.model.CustomerRecord
import com.musalia.vendie.domain.model.SupplierRecord

enum class DirectoryTab { CUSTOMERS, SUPPLIERS }

data class DirectoryUiState(
    val activeTab: DirectoryTab = DirectoryTab.CUSTOMERS,
    val customers: List<CustomerRecord> = emptyList(),
    val suppliers: List<SupplierRecord> = emptyList(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)