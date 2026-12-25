package com.musalia.vendie

import com.musalia.vendie.core.sync.SyncStatusPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncStatusPolicyTest {
    @Test
    fun buildIdempotencyKey_isDeterministicAndUppercase() {
        val key = SyncStatusPolicy.buildIdempotencyKey("biz-1", "create_sale", "rec-9")
        assertEquals("biz-1:CREATE_SALE:rec-9", key)
    }

    @Test
    fun canRetry_respectsMaxRetries() {
        assertTrue(SyncStatusPolicy.canRetry(0))
        assertTrue(SyncStatusPolicy.canRetry(4))
        assertFalse(SyncStatusPolicy.canRetry(5))
    }

    @Test
    fun nextBackoffSeconds_doublesAndCapsAtOneHour() {
        assertEquals(30L, SyncStatusPolicy.nextBackoffSeconds(0))
        assertEquals(30L, SyncStatusPolicy.nextBackoffSeconds(1))
        assertEquals(60L, SyncStatusPolicy.nextBackoffSeconds(2))
        assertEquals(3600L, SyncStatusPolicy.nextBackoffSeconds(10))
    }
}