package com.musalia.vendie

import com.musalia.vendie.core.sync.SyncConflictInput
import com.musalia.vendie.core.sync.SyncConflictResolver
import com.musalia.vendie.core.sync.SyncEntityKind
import com.musalia.vendie.core.sync.SyncResolutionAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncConflictResolverTest {
    @Test
    fun marksSyncedWhenServerAlreadyAcceptedIdempotencyKey() {
        val decision = SyncConflictResolver.resolve(
            SyncConflictInput(
                idempotencyKey = "idem-123",
                entityKind = SyncEntityKind.PAYMENT,
                localVersion = 1L,
                remoteVersion = 2L,
                serverAlreadyAcceptedKey = true,
                localUpdatedAtEpochMs = 100L,
                remoteUpdatedAtEpochMs = 200L
            )
        )
        assertEquals(SyncResolutionAction.MARK_SYNCED_CONFIRMED, decision.action)
    }

    @Test
    fun appendsBothForMultiDevicePaymentsAndFinancialEntries() {
        val decision = SyncConflictResolver.resolve(
            SyncConflictInput(
                idempotencyKey = "idem-pay-2",
                entityKind = SyncEntityKind.PAYMENT,
                localVersion = 1L,
                remoteVersion = 2L,
                serverAlreadyAcceptedKey = false,
                localUpdatedAtEpochMs = 100L,
                remoteUpdatedAtEpochMs = 200L
            )
        )
        assertEquals(SyncResolutionAction.APPEND_BOTH, decision.action)
    }

    @Test
    fun appliesRemoteAndFlagsConflictForNewerBusinessEdit() {
        val decision = SyncConflictResolver.resolve(
            SyncConflictInput(
                idempotencyKey = "idem-biz-1",
                entityKind = SyncEntityKind.BUSINESS_PROFILE,
                localVersion = 1L,
                remoteVersion = 2L,
                serverAlreadyAcceptedKey = false,
                localUpdatedAtEpochMs = 100L,
                remoteUpdatedAtEpochMs = 300L
            )
        )
        assertEquals(SyncResolutionAction.APPLY_REMOTE_AND_FLAG_CONFLICT, decision.action)
        assertTrue(decision.requiresUserReview)
    }
}