package com.musalia.vendie.domain.model

object WorkItemCompletionPolicy {
    fun canComplete(currentStatus: String): Boolean {
        val normalized = currentStatus.trim().uppercase()
        return normalized == "PENDING" || normalized == "IN_PROGRESS" || normalized == "OPEN"
    }

    fun completedStatus(): String = "COMPLETED"

    fun completionMessage(title: String, status: WorkItemStatus): String = when (status) {
        WorkItemStatus.IN_PROGRESS -> "Started '$title'."
        WorkItemStatus.COMPLETED -> "Completed '$title'."
        else -> "Updated '$title' to ${status.name.lowercase().replace('_', ' ')}."
    }

    fun auditDetails(title: String, completedAtEpochMs: Long): String =
        "Completed '$title' at $completedAtEpochMs"
}