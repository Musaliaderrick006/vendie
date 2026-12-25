package com.musalia.vendie

import com.musalia.vendie.core.common.IdGenerator
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class IdGeneratorTest {
    @Test
    fun newId_generatesDistinctValidUuids() {
        val first = IdGenerator.newId()
        val second = IdGenerator.newId()
        assertNotEquals(first, second)
        assertTrue(UUID.fromString(first).toString().isNotBlank())
    }
}