package com.musalia.vendie

import com.musalia.vendie.core.navigation.SubHubIntegrationHelper
import com.musalia.vendie.core.sync.SyncEnvelopeMapper
import com.musalia.vendie.domain.model.BusinessPassportRecord
import com.musalia.vendie.domain.model.SyncOperationRecord
import com.musalia.vendie.domain.model.SyncStatus
import com.musalia.vendie.feature.passport.PassportUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncEnvelopeAndHubAdapterTest {
    @Test
    fun syncEnvelopeMapper_normalizesFieldsAndIdempotencyKey() {
        val record = SyncOperationRecord(
            id = "op-1",
            businessId = " biz-1 ",
            operationType = "create_sale",
            recordId = " rec-1 ",
            idempotencyKey = "",
            status = SyncStatus.PENDING,
            retryCount = 1,
            lastError = null,
            createdAtEpochMs = 10L,
            updatedAtEpochMs = 10L
        )
        val env = SyncEnvelopeMapper.fromRecord(record)
        assertEquals("biz-1:CREATE_SALE:rec-1", env.idempotencyKey)
        assertEquals("CREATE_SALE", env.operationType)
        assertEquals(1, env.retryCount)
    }

    @Test
    fun subHubIntegrationHelper_updatesConsentAndSetsStatusMessage() {
        val initial = PassportUiState(
            passport = BusinessPassportRecord(
                businessId = "biz-1",
                displayName = "Kahawa Kiosk",
                category = "Retail",
                updatedAtEpochMs = 1L
            )
        )
        val next = SubHubIntegrationHelper.togglePassportConsent(initial, shareContactDetails = true)
        assertTrue(next.passport.consent.shareContactDetails)
        assertEquals("Passport sharing preferences updated.", next.statusMessage)
    }
}