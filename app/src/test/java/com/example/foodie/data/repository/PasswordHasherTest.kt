package com.example.foodie.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The stored password used to be the password. These cover the hashing that
 * replaced it, including the properties that make storing a hash worth anything:
 * a per-account salt, and no way back to the input.
 */
class PasswordHasherTest {

    @Test
    fun `the right password verifies`() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("correct horse battery staple", salt)
        assertTrue(PasswordHasher.verify("correct horse battery staple", salt, hash))
    }

    @Test
    fun `a wrong password does not`() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("correct horse battery staple", salt)
        assertFalse(PasswordHasher.verify("Correct horse battery staple", salt, hash))
        assertFalse(PasswordHasher.verify("", salt, hash))
    }

    @Test
    fun `the same password under two salts gives two hashes`() {
        // Without a per-account salt, one precomputed table covers every
        // install, and two people with the same password are visibly the same.
        val hashA = PasswordHasher.hash("hunter2", PasswordHasher.newSalt())
        val hashB = PasswordHasher.hash("hunter2", PasswordHasher.newSalt())
        assertNotEquals(hashA, hashB)
    }

    @Test
    fun `the same password under the same salt is stable`() {
        val salt = PasswordHasher.newSalt()
        assertEquals(PasswordHasher.hash("hunter2", salt), PasswordHasher.hash("hunter2", salt))
    }

    @Test
    fun `the hash does not contain the password`() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("hunter2", salt)
        assertFalse(hash.contains("hunter2"))
    }

    @Test
    fun `a salt is 16 bytes and a hash is 32, hex encoded`() {
        val salt = PasswordHasher.newSalt()
        assertEquals(32, salt.length)
        assertEquals(64, PasswordHasher.hash("x", salt).length)
    }

    @Test
    fun `two salts differ`() {
        assertNotEquals(PasswordHasher.newSalt(), PasswordHasher.newSalt())
    }

    @Test
    fun `an empty salt or hash is refused rather than throwing`() {
        // verify is reached with whatever is in the store, including nothing at
        // all on a fresh install, so it has to answer false rather than crash.
        assertFalse(PasswordHasher.verify("x", "", "abcd"))
        assertFalse(PasswordHasher.verify("x", "0011223344556677", ""))
    }
}
