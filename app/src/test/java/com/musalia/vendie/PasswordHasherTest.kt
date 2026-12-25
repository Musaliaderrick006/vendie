package com.musalia.vendie

import com.musalia.vendie.core.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun hashAndVerify_acceptsMatchingPasswordAndRejectsWrongPassword() {
        val first = PasswordHasher.hash("VendiePass123")
        val second = PasswordHasher.hash("VendiePass123")
        assertNotEquals(first.saltBase64, second.saltBase64)
        assertTrue(PasswordHasher.verify("VendiePass123", first.hashBase64, first.saltBase64))
        assertFalse(PasswordHasher.verify("WrongPass", first.hashBase64, first.saltBase64))
    }
}