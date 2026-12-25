package com.musalia.vendie.data.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.data.local.dao.WorkItemDao
import com.musalia.vendie.data.local.entity.WorkItemEntity
import com.musalia.vendie.domain.model.WorkItemKind
import com.musalia.vendie.domain.model.WorkItemRecord
import com.musalia.vendie.domain.model.WorkItemStatus
import com.musalia.vendie.domain.repository.WorkItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalWorkItemRepository(
    private val workItemDao: WorkItemDao
) : WorkItemRepository {

    override fun observeWorkItems(businessId: String): Flow<List<WorkItemRecord>> =
        workItemDao.observeByBusiness(businessId).map { list ->
            list.map { it.toRecord() }
        }

    override suspend fun createWorkItem(
        businessId: String,
        kind: WorkItemKind,
        title: String,
        customerName: String?,
        estimatedAmountCents: Long?,
        scheduledAtEpochMs: Long?
    ): AppResult<WorkItemRecord> {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            return AppResult.Error("Work item title is required.")
        }
        if (estimatedAmountCents != null && estimatedAmountCents < 0L) {
            return AppResult.Error("Estimated amount cannot be negative.")
        }
        val now = System.currentTimeMillis()
        val entity = WorkItemEntity(
            id = IdGenerator.newId(),
            businessId = businessId,
            kind = kind.name,
            title = cleanTitle,
            customerName = customerName?.trim()?.ifBlank { null },
            status = WorkItemStatus.PENDING.name,
            estimatedAmountCents = estimatedAmountCents,
            scheduledAtEpochMs = scheduledAtEpochMs,
            createdAtEpochMs = now
        )
        workItemDao.upsert(entity)
        return AppResult.Success(entity.toRecord())
    }

    override suspend fun updateStatus(
        businessId: String,
        workItemId: String,
        newStatus: WorkItemStatus
    ) {
        val existing = workItemDao.getById(workItemId) ?: return
        if (existing.businessId != businessId) return
        workItemDao.updateStatus(workItemId, newStatus.name)
    }

    private fun WorkItemEntity.toRecord(): WorkItemRecord = WorkItemRecord(
        id = id,
        businessId = businessId,
        kind = runCatching { WorkItemKind.valueOf(kind) }.getOrDefault(WorkItemKind.ORDER),
        title = title,
        customerName = customerName,
        status = runCatching { WorkItemStatus.valueOf(status) }.getOrDefault(WorkItemStatus.PENDING),
        estimatedAmountCents = estimatedAmountCents,
        scheduledAtEpochMs = scheduledAtEpochMs,
        createdAtEpochMs = createdAtEpochMs
    )
}