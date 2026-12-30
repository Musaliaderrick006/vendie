package com.musalia.vendie

import com.musalia.vendie.core.common.Tr
import com.musalia.vendie.core.common.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class TrTest {
    @After
    fun backToEnglish() {
        Tr.language = "en"
    }

    @Test
    fun english_fillsInValues() {
        assertEquals("Owes KES 50", tr("Owes {0}", "KES 50"))
    }

    @Test
    fun swahili_translatesAndFillsInValues() {
        Tr.language = "sw"
        assertEquals("Anadaiwa KES 50", tr("Owes {0}", "KES 50"))
    }

    @Test
    fun swahili_keepsUnknownTextAsItIs() {
        Tr.language = "sw"
        assertEquals("Mama Amina", tr("Mama Amina"))
    }
}
