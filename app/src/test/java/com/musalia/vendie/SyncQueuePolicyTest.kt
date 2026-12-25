package com.musalia.vendie
import com.musalia.vendie.core.sync.SyncStatusPolicy
import org.junit.Assert.assertNotNull
import org.junit.Test
class SyncQueuePolicyTest {
  @Test fun policyObjectIsAccessible() {
    assertNotNull(SyncStatusPolicy)
  }
}
