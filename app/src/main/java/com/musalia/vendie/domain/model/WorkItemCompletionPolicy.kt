package com.musalia.vendie.domain.model

object WorkItemCompletionPolicy {
    fun canComplete(currentStatus: String): Boolean {
        val normalized = currentStatus.trim().uppercase()
        return normalized == "PENDING" || normalized == "IN_PROGRESS" || normalized == "OPEN"
    }

    fun completedStatus(): String = "COMPLETED"

    fun auditDetails(title: String, completedAtEpochMs: Long): String =
        "Completed '$title' at $completedAtEpochMs"
}