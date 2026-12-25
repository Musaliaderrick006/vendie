package com.musalia.vendie.domain.model

object WorkItemTransitions {
    fun nextStatus(current: WorkItemStatus): WorkItemStatus? = when (current) {
        WorkItemStatus.PENDING -> WorkItemStatus.IN_PROGRESS
        WorkItemStatus.IN_PROGRESS -> WorkItemStatus.COMPLETED
        WorkItemStatus.COMPLETED -> null
        WorkItemStatus.CANCELLED -> null
    }

    fun actionLabel(current: WorkItemStatus): String? = when (current) {
        WorkItemStatus.PENDING -> "Start"
        WorkItemStatus.IN_PROGRESS -> "Complete"
        WorkItemStatus.COMPLETED -> null
        WorkItemStatus.CANCELLED -> null
    }
}