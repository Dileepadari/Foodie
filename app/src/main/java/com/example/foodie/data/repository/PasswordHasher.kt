package com.example.foodie.data.repository

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted PBKDF2 hashing for the locally stored account.
 *
 * The app keeps its single account on the device with no server behind it, so
 * the stored value is the only thing standing between someone holding the file
 * and the user's password - which people reuse. Storing it verbatim, as this
 * did, means reading the DataStore file is reading the password.
 *
 * PBKDF2WithHmacSHA1 rather than SHA256: the SHA256 variant only arrived in
 * API 26 and this app supports 24.
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16

    /** A fresh random salt, hex encoded for storing beside the hash. */
    fun newSalt(): String {
        val salt = ByteArray(SALT_LENGTH_BYTES)
        SecureRandom().nextBytes(salt)
        return salt.toHex()
    }

    /** The hash of [password] under [saltHex], hex encoded. */
    fun hash(password: String, saltHex: String): String {
        val spec = PBEKeySpec(password.toCharArray(), saltHex.fromHex(), ITERATIONS, KEY_LENGTH_BITS)
        return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded.toHex()
    }

    /**
     * Whether [password] produces [expectedHash] under [saltHex].
     *
     * Compared with MessageDigest.isEqual, which is constant time. String
     * equality returns as soon as two characters differ, and the time that
     * takes is a measurement of how much of the hash the caller guessed.
     */
    fun verify(password: String, saltHex: String, expectedHash: String): Boolean {
        if (saltHex.isEmpty() || expectedHash.isEmpty()) return false
        return MessageDigest.isEqual(hash(password, saltHex).fromHex(), expectedHash.fromHex())
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHex(): ByteArray =
        ByteArray(length / 2) { substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}
