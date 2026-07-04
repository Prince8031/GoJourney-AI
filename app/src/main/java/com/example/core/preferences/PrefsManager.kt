package com.example.core.preferences

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("gojourney_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_DARK_MODE_PREFERRED = "dark_mode_preferred"
        private const val KEY_USER_LOGGED_IN = "user_logged_in"
        private const val KEY_USER_UID = "user_uid"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_LOGIN_METHOD = "user_login_method"
        private const val KEY_USER_IS_GUEST = "user_is_guest"
    }

    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()

    var isDarkModePreferred: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE_PREFERRED, true) // Default to rich Dark Mode as it is more premium
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE_PREFERRED, value).apply()

    var isUserLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_USER_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_USER_LOGGED_IN, value).apply()

    var simulatedUid: String?
        get() = prefs.getString(KEY_USER_UID, null)
        set(value) = prefs.edit().putString(KEY_USER_UID, value).apply()

    var simulatedUserName: String?
        get() = prefs.getString(KEY_USER_NAME, null)
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var simulatedUserEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var simulatedLoginMethod: String?
        get() = prefs.getString(KEY_USER_LOGIN_METHOD, null)
        set(value) = prefs.edit().putString(KEY_USER_LOGIN_METHOD, value).apply()

    var simulatedIsGuest: Boolean
        get() = prefs.getBoolean(KEY_USER_IS_GUEST, false)
        set(value) = prefs.edit().putBoolean(KEY_USER_IS_GUEST, value).apply()

    fun clear() {
        prefs.edit().clear().apply()
    }
}
