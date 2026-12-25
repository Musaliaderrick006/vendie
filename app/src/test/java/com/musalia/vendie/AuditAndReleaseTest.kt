package com.musalia.vendie

import com.musalia.vendie.domain.model.AuditEventFormatter
import com.musalia.vendie.domain.model.AuditEventRecord
import com.musalia.vendie.domain.model.ReleaseChecklistValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditAndReleaseTest {
    @Test
    fun auditFormatter_includesActionRefAndDetails() {
        val event = AuditEventRecord(
            id = "ev-1",
            businessId = "biz-1",
            userId = "user-12345678",
            action = "REVERSAL",
            recordRef = "tx-98765432",
            details = "Duplicate cash entry",
            createdAtEpochMs = 1L
        )
        val line = AuditEventFormatter.summarize(event)
        assertTrue(line.contains("REVERSAL"))
        assertTrue(line.contains("tx-98765"))
        assertTrue(line.contains("Duplicate cash entry"))
    }

    @Test
    fun releaseValidator_blocksFirebaseAndMissingDocs() {
        val report = ReleaseChecklistValidator.evaluate(
            schemaVersion = 7,
            hasMigrationsUpToSchema = true,
            hasPrivacyPolicyDoc = false,
            hasTermsDoc = true,
            usesFirebase = true
        )
        assertFalse(report.isReady)
        assertEquals(2, report.missingChecks.size)
    }
}