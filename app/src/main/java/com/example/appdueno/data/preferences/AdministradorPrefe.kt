package com.example.appdueno.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object AdministradorPrefe {

    private const val PREFS_NAME = "app_preferences"
    private const val AUTH_TOKEN_KEY = "auth_token"

    private var prefs: SharedPreferences? = null

    fun initialize(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun getAuthToken(): String? = prefs?.getString(AUTH_TOKEN_KEY, null)

    fun setAuthToken(token: String?) {
        prefs?.edit {
            if (token == null) remove(AUTH_TOKEN_KEY) else putString(AUTH_TOKEN_KEY, token)
        }
    }

    fun clearAuthToken() {
        prefs?.edit { remove(AUTH_TOKEN_KEY) }
    }
}
