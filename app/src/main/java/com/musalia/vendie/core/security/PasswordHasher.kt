package com.musalia.vendie.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    private val DECODE_TABLE = IntArray(128) { -1 }.apply {
        ALPHABET.forEachIndexed { idx, ch -> this[ch.code] = idx }
    }

    data class HashedPassword(
        val hashBase64: String,
        val saltBase64: String
    )

    fun hash(password: String): HashedPassword {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val derived = deriveKey(password.toCharArray(), salt)
        return HashedPassword(
            hashBase64 = encodeBase64(derived),
            saltBase64 = encodeBase64(salt)
        )
    }

    fun verify(password: String, expectedHashBase64: String, saltBase64: String): Boolean {
        val salt = runCatching { decodeBase64(saltBase64) }.getOrNull() ?: return false
        val expected = runCatching { decodeBase64(expectedHashBase64) }.getOrNull() ?: return false
        val actual = deriveKey(password.toCharArray(), salt)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    internal fun encodeBase64(data: ByteArray): String {
        if (data.isEmpty()) return ""
        val out = StringBuilder(((data.size + 2) / 3) * 4)
        var i = 0
        while (i + 2 < data.size) {
            val b0 = data[i].toInt() and 0xFF
            val b1 = data[i + 1].toInt() and 0xFF
            val b2 = data[i + 2].toInt() and 0xFF
            out.append(ALPHABET[b0 ushr 2])
            out.append(ALPHABET[((b0 and 0x03) shl 4) or (b1 ushr 4)])
            out.append(ALPHABET[((b1 and 0x0F) shl 2) or (b2 ushr 6)])
            out.append(ALPHABET[b2 and 0x3F])
            i += 3
        }
        val rem = data.size - i
        if (rem == 1) {
            val b0 = data[i].toInt() and 0xFF
            out.append(ALPHABET[b0 ushr 2])
            out.append(ALPHABET[(b0 and 0x03) shl 4])
            out.append("==")
        } else if (rem == 2) {
            val b0 = data[i].toInt() and 0xFF
            val b1 = data[i + 1].toInt() and 0xFF
            out.append(ALPHABET[b0 ushr 2])
            out.append(ALPHABET[((b0 and 0x03) shl 4) or (b1 ushr 4)])
            out.append(ALPHABET[(b1 and 0x0F) shl 2])
            out.append('=')
        }
        return out.toString()
    }

    internal fun decodeBase64(input: String): ByteArray {
        val clean = input.replace("\r", "").replace("\n", "").trim()
        if (clean.isEmpty()) return ByteArray(0)
        require(clean.length % 4 == 0) { "Invalid Base64 length" }
        val pad = when {
            clean.endsWith("==") -> 2
            clean.endsWith("=") -> 1
            else -> 0
        }
        val out = ByteArray((clean.length / 4) * 3 - pad)
        var outIdx = 0
        var i = 0
        while (i < clean.length) {
            val c0 = clean[i].code
            val c1 = clean[i + 1].code
            val c2 = clean[i + 2].code
            val c3 = clean[i + 3].code

            val v0 = if (c0 < 128) DECODE_TABLE[c0] else -1
            val v1 = if (c1 < 128) DECODE_TABLE[c1] else -1
            require(v0 >= 0 && v1 >= 0) { "Invalid Base64 character" }

            val isLastBlock = i + 4 == clean.length
            val v2 = if (isLastBlock && clean[i + 2] == '=') 0 else if (c2 < 128) DECODE_TABLE[c2] else -1
            val v3 = if (isLastBlock && clean[i + 3] == '=') 0 else if (c3 < 128) DECODE_TABLE[c3] else -1
            require(v2 >= 0 && v3 >= 0) { "Invalid Base64 character" }

            out[outIdx++] = (((v0 shl 2) or (v1 ushr 4)) and 0xFF).toByte()
            if (outIdx < out.size) {
                out[outIdx++] = ((((v1 and 0x0F) shl 4) or (v2 ushr 2)) and 0xFF).toByte()
            }
            if (outIdx < out.size) {
                out[outIdx++] = ((((v2 and 0x03) shl 6) or v3) and 0xFF).toByte()
            }
            i += 4
        }
        return out
    }
}