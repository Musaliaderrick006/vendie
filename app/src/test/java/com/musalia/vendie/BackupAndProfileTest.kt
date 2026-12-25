package com.musalia.vendie

import com.musalia.vendie.domain.model.BusinessProfileValidator
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.OfflineBackupPackager
import com.musalia.vendie.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupAndProfileTest {
    @Test
    fun offlineBackupPackager_buildsManifestCsvAndSafeFileName() {
        val entries = listOf(
            LedgerEntryRecord("1", "biz-1", LedgerEntryType.SALE, PaymentMethod.CASH, 12000L, null, null, null, null, 500L)
        )
        val bundle = OfflineBackupPackager.build(
            businessId = "biz-1",
            businessName = "Mama Amina's Kiosk!",
            currencyCode = "KES",
            entries = entries,
            customerCount = 3,
            supplierCount = 1,
            pendingSyncCount = 0,
            generatedAtEpochMs = 1700000000000L
        )
        assertEquals(1, bundle.manifest.ledgerRowCount)
        assertEquals("vendie_backup_mama_amina_s_kiosk_1700000000000.csv", bundle.suggestedFileName)
        assertTrue(bundle.ledgerCsv.lines().size == 2)
    }

    @Test
    fun businessProfileValidator_checksNameCategoryAndIsoCurrency() {
        assertTrue(BusinessProfileValidator.validate("Kahawa Kiosk", "Retail", "kes").isSuccess)
        assertTrue(BusinessProfileValidator.validate("A", "Retail", "KES").isFailure)
        assertTrue(BusinessProfileValidator.validate("Kahawa Kiosk", "", "KES").isFailure)
        assertTrue(BusinessProfileValidator.validate("Kahawa Kiosk", "Retail", "KS").isFailure)
    }
}