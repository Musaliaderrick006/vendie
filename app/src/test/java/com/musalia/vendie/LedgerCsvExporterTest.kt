package com.musalia.vendie

import com.musalia.vendie.domain.model.LedgerCsvExporter
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerCsvExporterTest {
    @Test
    fun toCsv_escapesCommasAndQuotesSafely() {
        val entries = listOf(
            LedgerEntryRecord(
                id = "e1",
                businessId = "b1",
                type = LedgerEntryType.SALE,
                paymentMethod = PaymentMethod.MOBILE_MONEY,
                amountCents = 125000L,
                catalogItemId = null,
                quantity = null,
                customerName = "Mama Amina, Kiosk",
                note = "Said \"paid\"",
                createdAtEpochMs = 1700000000000L
            )
        )
        val csv = LedgerCsvExporter.toCsv(entries)
        val lines = csv.lines()
        assertEquals(2, lines.size)
        assertTrue(lines[1].contains("\"Mama Amina, Kiosk\""))
        assertTrue(lines[1].contains("\"Said \"\"paid\"\"\""))
    }
}