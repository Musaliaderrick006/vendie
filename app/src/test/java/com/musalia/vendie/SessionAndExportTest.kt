package com.musalia.vendie

import com.musalia.vendie.core.security.BusinessRole
import com.musalia.vendie.core.security.SessionGuard
import com.musalia.vendie.domain.model.ExportManifestBuilder
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionAndExportTest {
    @Test
    fun sessionGuard_enforcesRoleBoundariesAndActiveBusiness() {
        assertTrue(SessionGuard.canWriteLedger(BusinessRole.CASHIER))
        assertFalse(SessionGuard.canWriteLedger(BusinessRole.VIEWER))
        assertTrue(SessionGuard.canManageTeamOrExport(BusinessRole.OWNER))
        assertFalse(SessionGuard.canManageTeamOrExport(BusinessRole.CASHIER))
        assertTrue(SessionGuard.requireActiveBusiness("biz-1").isSuccess)
        assertTrue(SessionGuard.requireActiveBusiness("  ").isFailure)
    }

    @Test
    fun exportManifestBuilder_populatesCountsAndSchemaVersion() {
        val entries = listOf(
            LedgerEntryRecord("1", "biz-1", LedgerEntryType.SALE, PaymentMethod.CASH, 5000L, null, null, null, null, 100L)
        )
        val manifest = ExportManifestBuilder.build(
            businessId = "biz-1",
            currencyCode = "kes",
            generatedAtEpochMs = 999L,
            entries = entries,
            customerCount = 4,
            supplierCount = 2,
            pendingSyncCount = 1
        )
        assertEquals("KES", manifest.currencyCode)
        assertEquals(1, manifest.ledgerRowCount)
        assertEquals(4, manifest.customerCount)
        assertEquals(2, manifest.supplierCount)
        assertEquals(1, manifest.pendingSyncCount)
        assertEquals(7, manifest.schemaVersion)
    }
}