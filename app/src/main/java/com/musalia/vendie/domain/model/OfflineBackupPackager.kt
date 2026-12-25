package com.musalia.vendie.domain.model

data class OfflineBackupBundle(
    val manifest: ExportManifest,
    val ledgerCsv: String,
    val suggestedFileName: String
)

object OfflineBackupPackager {
    fun build(
        businessId: String,
        businessName: String,
        currencyCode: String,
        entries: List<LedgerEntryRecord>,
        customerCount: Int,
        supplierCount: Int,
        pendingSyncCount: Int,
        generatedAtEpochMs: Long = System.currentTimeMillis()
    ): OfflineBackupBundle {
        val manifest = ExportManifestBuilder.build(
            businessId = businessId,
            currencyCode = currencyCode,
            generatedAtEpochMs = generatedAtEpochMs,
            entries = entries,
            customerCount = customerCount,
            supplierCount = supplierCount,
            pendingSyncCount = pendingSyncCount
        )
        val slug = businessName
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "vendie_business" }
        return OfflineBackupBundle(
            manifest = manifest,
            ledgerCsv = LedgerCsvExporter.toCsv(entries),
            suggestedFileName = "vendie_backup_${slug}_${generatedAtEpochMs}.csv"
        )
    }
}