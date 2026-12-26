package com.musalia.vendie
import com.musalia.vendie.domain.model.WorkItemCompletionPolicy
import org.junit.Assert.*
import org.junit.Test
class WorkItemCompletionPolicyTest {
  @Test fun allowsPendingAndBlocksAlreadyCompleted() {
    assertTrue(WorkItemCompletionPolicy.canComplete("PENDING"))
    assertTrue(WorkItemCompletionPolicy.canComplete(" open "))
    assertFalse(WorkItemCompletionPolicy.canComplete("COMPLETED"))
    assertEquals("COMPLETED", WorkItemCompletionPolicy.completedStatus())
  }
}
