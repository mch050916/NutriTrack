package com.chesterman.nutritrack.data

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/** Login, account claiming and the persisted session. */
class AccountRepository(
    private val patients: PatientDao,
    private val prefs: SharedPreferences,
) {
    private val _currentUserId = MutableStateFlow(prefs.getString(KEY_USER_ID, null))
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    val userIds = patients.observeIds()

    suspend fun login(userId: String, password: String): Result<Unit> = attempt {
        val patient = patients.get(userId)
        val valid = patient != null && withContext(Dispatchers.Default) {
            Passwords.verify(password, patient.passwordHash)
        }
        require(valid) { "Incorrect ID or password." }
        setSession(userId)
    }

    /** First visit: prove identity with the phone number on file, then set name and password. */
    suspend fun claim(userId: String, phoneNumber: String, name: String, password: String): Result<Unit> = attempt {
        val patient = patients.get(userId)
        require(patient != null && patient.phoneNumber == phoneNumber.trim()) {
            "That phone number doesn't match this ID."
        }
        require(patient.passwordHash.isEmpty()) { "This account is already claimed. Log in instead." }
        val hash = withContext(Dispatchers.Default) { Passwords.hash(password) }
        patients.update(patient.copy(name = name.trim(), passwordHash = hash))
        setSession(userId)
    }

    fun logout() = setSession(null)

    private fun setSession(userId: String?) {
        prefs.edit { putString(KEY_USER_ID, userId) }
        _currentUserId.value = userId
    }

    private companion object {
        const val KEY_USER_ID = "user_id"
    }
}
