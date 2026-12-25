package com.musalia.vendie.domain.model

object ExportManifestBuilder {
    fun build(
        businessId: String,
        currencyCode: String,
        generatedAtEpochMs: Long,
        entries: List<LedgerEntryRecord>,
        customerCount: Int,
        supplierCount: Int,
        pendingSyncCount: Int
    ): ExportManifest = ExportManifest(
        businessId = businessId.trim(),
        currencyCode = currencyCode.trim().uppercase().ifEmpty { "KES" },
        generatedAtEpochMs = generatedAtEpochMs,
        ledgerRowCount = entries.size,
        customerCount = customerCount.coerceAtLeast(0),
        supplierCount = supplierCount.coerceAtLeast(0),
        pendingSyncCount = pendingSyncCount.coerceAtLeast(0),
        schemaVersion = 7
    )
}