package com.musalia.vendie
import com.musalia.vendie.core.sync.SyncStatusPolicy
import org.junit.Assert.*
import org.junit.Test
class SyncQueuePolicyTest {
  @Test fun retryCeilingAndBackoffCap() {
    assertTrue(SyncStatusPolicy.canRetry(0))
    assertTrue(SyncStatusPolicy.canRetry(4))
    assertFalse(SyncStatusPolicy.canRetry(SyncStatusPolicy.MAX_RETRIES))
    assertEquals(30L, SyncStatusPolicy.nextBackoffSeconds(0))
    assertTrue(SyncStatusPolicy.nextBackoffSeconds(3) > SyncStatusPolicy.nextBackoffSeconds(1))
    assertEquals(3600L, SyncStatusPolicy.nextBackoffSeconds(20))
  }
  @Test fun idempotencyKeyNormalizesParts() {
    val k = SyncStatusPolicy.buildIdempotencyKey(" biz-1 ", " sale ", " r-9 ")
    assertEquals("biz-1:SALE:r-9", k)
  }
}
