package com.firstapp.emptracker.data.model

import android.content.Context
import com.firstapp.emptracker.App
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class User(val name: String, val email: String, val role: String)

object UserSession {
    private const val PREFS_NAME = "user_session"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_ROLE = "user_role"

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val sharedPreferences = App.appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        val name = sharedPreferences.getString(KEY_USER_NAME, null)
        val email = sharedPreferences.getString(KEY_USER_EMAIL, null)
        val role = sharedPreferences.getString(KEY_USER_ROLE, null)

        if (name != null && email != null && role != null) {
            _currentUser.value = User(name, email, role)
        }
    }

    fun login(user: User, rememberMe: Boolean = true) {
        _currentUser.value = user
        if (rememberMe) {
            with(sharedPreferences.edit()) {
                putString(KEY_USER_NAME, user.name)
                putString(KEY_USER_EMAIL, user.email)
                putString(KEY_USER_ROLE, user.role)
                apply()
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        with(sharedPreferences.edit()) {
            clear()
            apply()
        }
    }
}
