package com.musalia.vendie
import com.musalia.vendie.core.sync.SyncWorkerPlanner
import org.junit.Assert.*
import org.junit.Test
class SyncWorkerPlannerTest {
  @Test fun specForBusinessTrimsIdAndSetsBackoff() {
    val spec = SyncWorkerPlanner.specForBusiness(" biz-1 ", preferWifiOnly = true)
    assertEquals("vendie_sync_biz-1", spec.workName)
    assertTrue(spec.requiresUnmeteredNetwork)
    assertEquals(30L, spec.initialBackoffSeconds)
    assertEquals(6L, spec.repeatIntervalHours)
  }
  @Test fun evaluateBatchPreservesCounts() {
    val summary = SyncWorkerPlanner.evaluateBatch("biz-1", 5, 3, 1, 1)
    assertEquals(5, summary.attemptedCount)
    assertEquals(3, summary.syncedCount)
    assertEquals(1, summary.failedCount)
    assertEquals(1, summary.skippedMaxRetriesCount)
  }
}
