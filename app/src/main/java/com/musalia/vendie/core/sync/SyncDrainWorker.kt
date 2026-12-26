package com.musalia.vendie.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.musalia.vendie.core.database.VendieDatabase

class SyncDrainWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val businessId = inputData.getString(KEY_BUSINESS_ID) ?: return Result.failure()
        val db = VendieDatabase.getInstance(applicationContext)
        val pending = db.syncDao().pendingOperations(businessId)
        if (pending.isEmpty()) return Result.success()

        // Remote Appwrite transport is not yet configured; keep items queued for backoff retry.
        return Result.retry()
    }

    companion object {
        const val KEY_BUSINESS_ID = "business_id"
    }
}