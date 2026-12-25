package com.musalia.vendie

import com.musalia.vendie.core.sync.SyncWorkerPlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncWorkerPlannerTest {
    @Test
    fun specForBusiness_usesDeterministicNameAndBackoff() {
        val spec = SyncWorkerPlanner.specForBusiness("biz-42", preferWifiOnly = false)
        assertEquals("vendie_sync_biz-42", spec.workName)
        assertFalse(spec.requiresUnmeteredNetwork)
        assertEquals(30L, spec.initialBackoffSeconds)
        assertEquals(6L, spec.repeatIntervalHours)
    }

    @Test
    fun evaluateBatch_tracksCountsAccurately() {
        val summary = SyncWorkerPlanner.evaluateBatch("biz-42", 5, 3, 1, 1)
        assertEquals(5, summary.attemptedCount)
        assertEquals(3, summary.syncedCount)
        assertEquals(1, summary.failedCount)
        assertEquals(1, summary.skippedMaxRetriesCount)
    }
}