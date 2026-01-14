package com.fit2081.nutritrack

import android.content.Context
import android.content.SharedPreferences

/**
 *  Manage user's session using SharedPreferences.
 * **/
class SessionManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE
    )

    fun isFirstRun(): Boolean {
        return sharedPreferences.getBoolean(Constants.KEY_FIRST_RUN, true)
    }

    fun setFirstRunCompleted() {
        sharedPreferences.edit().putBoolean(Constants.KEY_FIRST_RUN, false).apply()
    }

    fun saveUserLoginState(userId: String, isLoggedIn: Boolean) {
        sharedPreferences.edit()
            .putString(Constants.KEY_USER_ID, userId)
            .putBoolean(Constants.KEY_USER_LOGGED_IN, isLoggedIn)
            .apply()
    }

    fun isUserLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(Constants.KEY_USER_LOGGED_IN, false)
    }

    fun getUserId(): String {
        return sharedPreferences.getString(Constants.KEY_USER_ID, "") ?: ""
    }

    fun logoutUser() {
        sharedPreferences.edit()
            .putBoolean(Constants.KEY_USER_LOGGED_IN, false)
            .putString(Constants.KEY_USER_ID, "")
            .apply()
    }
}