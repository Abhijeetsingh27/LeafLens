package com.example.androidproject

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        private const val PREF_NAME = "UserSession"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_TOKEN = "token"
        private const val KEY_EMAIL = "email"
        private const val KEY_USER_ID = "userId"
    }

    // Save login session
    fun saveLoginSession(token: String?, email: String?, userId: String? = null) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putString(KEY_TOKEN, token)
        editor.putString(KEY_EMAIL, email)
        userId?.let { editor.putString(KEY_USER_ID, it) }
        editor.apply()
    }

    fun isLoggedIn(): Boolean =
        prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getToken(): String? =
        prefs.getString(KEY_TOKEN, null)

    fun getEmail(): String? =
        prefs.getString(KEY_EMAIL, null)

    fun getUserId(): String? =
        prefs.getString(KEY_USER_ID, null)

    fun clearSession() {
        editor.clear()
        editor.apply()
    }

    fun logout() {
        clearSession()
    }
}
