package com.musalia.vendie.domain.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.WorkItemKind
import com.musalia.vendie.domain.model.WorkItemRecord
import com.musalia.vendie.domain.model.WorkItemStatus
import kotlinx.coroutines.flow.Flow

interface WorkItemRepository {
    fun observeWorkItems(businessId: String): Flow<List<WorkItemRecord>>
    suspend fun createWorkItem(
        businessId: String,
        kind: WorkItemKind,
        title: String,
        customerName: String?,
        estimatedAmountCents: Long?,
        scheduledAtEpochMs: Long?
    ): AppResult<WorkItemRecord>
    suspend fun updateStatus(businessId: String, workItemId: String, newStatus: WorkItemStatus)
}