package com.chesterman.nutritrack.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Salted PBKDF2 password hashing, stored as `base64(salt):base64(hash)`. */
object Passwords {
    private const val ITERATIONS = 120_000

    fun hash(password: String, salt: ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val encoder = Base64.getEncoder()
        return encoder.encodeToString(salt) + ":" + encoder.encodeToString(key)
    }

    fun verify(password: String, stored: String): Boolean {
        val salt = stored.substringBefore(':', "").ifEmpty { return false }
        val candidate = hash(password, Base64.getDecoder().decode(salt))
        return MessageDigest.isEqual(candidate.toByteArray(), stored.toByteArray())
    }
}
