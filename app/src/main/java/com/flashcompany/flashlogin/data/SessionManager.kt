package com.flashcompany.flashlogin.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(user: User) {
        prefs.edit()
            .putLong(KEY_ID, user.id)
            .putString(KEY_NAME, user.name)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_ROLE, user.role)
            .putString(KEY_PLAN, user.plan)
            .commit()
    }

    fun currentUser(): User? {
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        val role = prefs.getString(KEY_ROLE, null) ?: return null
        val plan = prefs.getString(KEY_PLAN, null) ?: return null
        return User(
            id = prefs.getLong(KEY_ID, -1L),
            name = name,
            email = email,
            role = role,
            plan = plan
        )
    }

    fun isAdmin(): Boolean = currentUser()?.isAdmin == true

    fun clear() {
        prefs.edit().clear().commit()
    }

    companion object {
        private const val PREFS_NAME = "flash_session"
        private const val KEY_ID = "user_id"
        private const val KEY_NAME = "user_name"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_ROLE = "user_role"
        private const val KEY_PLAN = "user_plan"
    }
}
