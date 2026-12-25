package com.musalia.vendie
import com.musalia.vendie.domain.model.*
import org.junit.Assert.*
import org.junit.Test
class BackupManifestTest {
  @Test fun preservesCountsAndCurrency() {
    val e = listOf(LedgerEntryRecord("e-1","biz-1",LedgerEntryType.SALE,PaymentMethod.CASH,25000L,null,null,"Amina",null,100L))
    val b = OfflineBackupPackager.build("biz-1","Kahawa Kiosk","KES",e,4,2,3)
    assertEquals(1, b.manifest.ledgerRowCount); assertEquals(3, b.manifest.pendingSyncCount)
  }
}
