package com.musalia.vendie.domain.model

object LedgerCsvExporter {
    private const val HEADER = "id,timestamp_ms,type,payment_method,amount_cents,customer_name,note"

    fun toCsv(entries: List<LedgerEntryRecord>): String {
        val lines = ArrayList<String>(entries.size + 1)
        lines += HEADER
        for (entry in entries) {
            lines += listOf(
                escape(entry.id),
                entry.createdAtEpochMs.toString(),
                escape(entry.type.name),
                escape(entry.paymentMethod.name),
                entry.amountCents.toString(),
                escape(entry.customerName.orEmpty()),
                escape(entry.note.orEmpty())
            ).joinToString(",")
        }
        return lines.joinToString("\n")
    }

    private fun escape(raw: String): String {
        val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        if (!needsQuotes) return raw
        return "\"" + raw.replace("\"", "\"\"") + "\""
    }
}