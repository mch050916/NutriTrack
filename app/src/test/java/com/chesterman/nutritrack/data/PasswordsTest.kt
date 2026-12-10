package com.chesterman.nutritrack.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordsTest {
    @Test
    fun verifiesOnlyTheRightPassword() {
        val stored = Passwords.hash("correct horse")
        assertTrue(Passwords.verify("correct horse", stored))
        assertFalse(Passwords.verify("wrong horse", stored))
    }

    @Test
    fun saltsEachHash() {
        assertNotEquals(Passwords.hash("same"), Passwords.hash("same"))
    }

    @Test
    fun unclaimedAccountsNeverVerify() {
        assertFalse(Passwords.verify("", ""))
        assertFalse(Passwords.verify("anything", ""))
    }
}
