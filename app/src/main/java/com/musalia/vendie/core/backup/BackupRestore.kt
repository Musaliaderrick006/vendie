package com.musalia.vendie.core.backup

import com.musalia.vendie.core.common.tr
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.database.VendieDatabase
import com.musalia.vendie.core.session.SessionStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Whole-database backup and restore through the phone's file picker. */
object DatabaseBackup {
    private const val DATABASE_NAME = "vendie.db"
    private const val OLDEST_RESTORABLE = 6
    private const val CURRENT_VERSION = 8

    suspend fun save(context: Context, db: VendieDatabase, target: Uri) = withContext(Dispatchers.IO) {
        // Move recent writes out of the journal so the single file is complete.
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { cursor ->
            check(cursor.moveToFirst() && cursor.getInt(0) == 0) { "The database is busy. Try again." }
        }
        val output = context.contentResolver.openOutputStream(target, "wt")
            ?: error("Could not open that location.")
        output.use { out -> context.getDatabasePath(DATABASE_NAME).inputStream().use { it.copyTo(out) } }
        Unit
    }

    suspend fun restore(context: Context, db: VendieDatabase, source: Uri) = withContext(Dispatchers.IO) {
        val candidate = File(context.cacheDir, "restore-candidate.db")
        val input = context.contentResolver.openInputStream(source) ?: error("Could not read that file.")
        input.use { stream -> candidate.outputStream().use { stream.copyTo(it) } }
        check(isVendieBackup(candidate)) { "That file is not a Vendie backup that this app can read." }

        val live = context.getDatabasePath(DATABASE_NAME)
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
        db.close()
        // Keep a safety copy of what is being replaced.
        if (live.exists()) live.copyTo(File(context.filesDir, "before-restore.db"), overwrite = true)
        File(live.path + "-wal").delete()
        File(live.path + "-shm").delete()
        candidate.copyTo(live, overwrite = true)
        candidate.delete()
        SessionStore(context).clear()
    }

    private fun isVendieBackup(file: File): Boolean = runCatching {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { database ->
            database.version in OLDEST_RESTORABLE..CURRENT_VERSION &&
                database.rawQuery(
                    "SELECT COUNT(*) FROM sqlite_master WHERE name IN ('room_master_table','businesses','ledger_entries')",
                    null
                ).use { it.moveToFirst() && it.getInt(0) == 3 }
        }
    }.getOrDefault(false)

    fun restartApp(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(launch)
        exitProcess(0)
    }
}

@Composable
fun BackupControls(db: VendieDatabase, showBackup: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    var pendingRestore by remember { mutableStateOf<Uri?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) scope.launch {
            message = runCatching { DatabaseBackup.save(context, db, uri) }
                .fold({ tr("Backup saved.") }, { tr("Backup failed: {0}", tr(it.message.orEmpty())) })
        }
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pendingRestore = uri
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showBackup) {
                OutlinedButton(onClick = {
                    val date = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(Date())
                    saveLauncher.launch("vendie-backup-$date.db")
                }) { Text(tr("Back up data")) }
            }
            OutlinedButton(onClick = { openLauncher.launch(arrayOf("*/*")) }) { Text(tr("Restore backup")) }
        }
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }

    pendingRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text(tr("Restore this backup?")) },
            text = { Text(tr("Everything now in the app will be replaced by the backup. The app will restart and you will sign in again.")) },
            confirmButton = {
                TextButton(onClick = {
                    pendingRestore = null
                    scope.launch {
                        runCatching { DatabaseBackup.restore(context, db, uri) }
                            .onSuccess { DatabaseBackup.restartApp(context) }
                            .onFailure { message = tr("Restore failed: {0}", tr(it.message.orEmpty())) }
                    }
                }) { Text(tr("Replace and restore")) }
            },
            dismissButton = { TextButton(onClick = { pendingRestore = null }) { Text(tr("Cancel")) } }
        )
    }
}
