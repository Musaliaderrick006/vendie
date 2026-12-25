package com.musalia.vendie

import com.musalia.vendie.domain.model.WorkItemStatus
import com.musalia.vendie.domain.model.WorkItemTransitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkItemTransitionsTest {
    @Test
    fun nextStatus_progressesLinearlyAndStopsAtTerminal() {
        assertEquals(WorkItemStatus.IN_PROGRESS, WorkItemTransitions.nextStatus(WorkItemStatus.PENDING))
        assertEquals(WorkItemStatus.COMPLETED, WorkItemTransitions.nextStatus(WorkItemStatus.IN_PROGRESS))
        assertNull(WorkItemTransitions.nextStatus(WorkItemStatus.COMPLETED))
        assertNull(WorkItemTransitions.nextStatus(WorkItemStatus.CANCELLED))
    }
}