package com.musalia.vendie
import com.musalia.vendie.domain.model.WorkItemCompletionPolicy
import com.musalia.vendie.domain.model.WorkItemStatus
import org.junit.Assert.*
import org.junit.Test
class WorkItemCompletionPolicyTest {
  @Test fun allowsPendingAndBlocksAlreadyCompleted() {
    assertTrue(WorkItemCompletionPolicy.canComplete("PENDING"))
    assertTrue(WorkItemCompletionPolicy.canComplete(" open "))
    assertFalse(WorkItemCompletionPolicy.canComplete("COMPLETED"))
    assertEquals("COMPLETED", WorkItemCompletionPolicy.completedStatus())
    assertEquals("Completed 'Order #1'.", WorkItemCompletionPolicy.completionMessage("Order #1", WorkItemStatus.COMPLETED))
  }
}
