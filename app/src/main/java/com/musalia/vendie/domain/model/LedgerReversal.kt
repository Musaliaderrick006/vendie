package com.musalia.vendie.domain.model

/** Cancelling never deletes history. It adds negative entries that point back to the original. */
object LedgerReversal {
    private const val PREFIX = "Reversal of "

    fun notePrefix(originalId: String) = "$PREFIX$originalId"

    /** The payment parts of one sale share a type and timestamp. */
    fun group(entries: List<LedgerEntryRecord>, target: LedgerEntryRecord): List<LedgerEntryRecord> =
        entries.filter {
            it.type == target.type && it.createdAtEpochMs == target.createdAtEpochMs && it.amountCents > 0L
        }

    fun canCancel(entries: List<LedgerEntryRecord>, target: LedgerEntryRecord): Boolean {
        if (target.amountCents <= 0L || target.type == LedgerEntryType.CREDIT_PAYMENT) return false
        val anchor = group(entries, target).minOfOrNull { it.id } ?: return false
        return entries.none { it.note?.startsWith(notePrefix(anchor)) == true }
    }

    /** Hides the internal id from the screen. */
    fun displayNote(note: String?): String? {
        if (note == null || !note.startsWith(PREFIX)) return note
        val reason = note.substringAfter(" • ", "")
        return if (reason.isEmpty()) "Cancellation" else "Cancellation: $reason"
    }
}
