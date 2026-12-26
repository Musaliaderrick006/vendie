package com.musalia.vendie.core.export

import android.content.Context
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.data.local.dao.SyncDao
import com.musalia.vendie.data.local.entity.AuditEventEntity
import com.musalia.vendie.domain.model.OfflineBackupBundle
import java.io.File

data class PersistedExportResult(
    val csvFile: File,
    val manifestFile: File,
    val rowCount: Int
)

object BackupExportStore {
    fun saveBundle(
        context: Context,
        bundle: OfflineBackupBundle,
        businessName: String = "Vendie"
    ): PersistedExportResult {
        val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = bundle.suggestedFileName.ifBlank { "vendie_backup.csv" }
        val csvFile = File(exportsDir, safeName)
        csvFile.writeText(bundle.ledgerCsv, Charsets.UTF_8)

        val manifestBase = safeName.substringBeforeLast('.', safeName)
        val manifestFile = File(exportsDir, "${manifestBase}_manifest.json")
        val m = bundle.manifest
        val manifestJson = buildString {
            append('{')
            append("\"businessId\":\"${escapeJson(m.businessId)}\",")
            append("\"businessName\":\"${escapeJson(businessName)}\",")
            append("\"currencyCode\":\"${escapeJson(m.currencyCode)}\",")
            append("\"ledgerRowCount\":${m.ledgerRowCount},")
            append("\"pendingSyncCount\":${m.pendingSyncCount},")
            append("\"generatedAtEpochMs\":${m.generatedAtEpochMs}")
            append('}')
        }
        manifestFile.writeText(manifestJson, Charsets.UTF_8)

        return PersistedExportResult(
            csvFile = csvFile,
            manifestFile = manifestFile,
            rowCount = m.ledgerRowCount
        )
    }

    suspend fun recordExportAudit(
        syncDao: SyncDao,
        businessId: String,
        userId: String?,
        result: PersistedExportResult,
        nowEpochMs: Long = System.currentTimeMillis()
    ) {
        syncDao.insertAuditEvent(
            AuditEventEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                userId = userId,
                action = "BACKUP_EXPORTED",
                recordRef = result.csvFile.name,
                details = "${result.rowCount} rows -> ${result.manifestFile.name}",
                createdAtEpochMs = nowEpochMs
            )
        )
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")
}