package com.example.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PasswordHasher {
    private val random = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(16)
        random.nextBytes(salt)
        val saltB64 = Base64.getEncoder().encodeToString(salt)
        val digest = sha256(saltB64, password)
        return "$saltB64:$digest"
    }

    fun verify(password: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        val saltB64 = parts[0]
        val expected = parts[1]
        val actual = sha256(saltB64, password)
        return MessageDigest.isEqual(expected.toByteArray(), actual.toByteArray())
    }

    private fun sha256(salt: String, password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt.toByteArray(Charsets.UTF_8))
        md.update(":".toByteArray(Charsets.UTF_8))
        val bytes = md.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
