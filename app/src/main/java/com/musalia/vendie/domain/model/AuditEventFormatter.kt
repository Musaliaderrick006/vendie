package com.musalia.vendie.domain.model

object AuditEventFormatter {
    fun summarize(event: AuditEventRecord): String {
        val actor = event.userId?.take(8) ?: "system"
        val ref = event.recordRef?.take(8)?.let { " #$it" }.orEmpty()
        val detail = event.details?.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
        return "${event.action}$ref by $actor$detail"
    }
}