package com.example.yemekhane.data

import android.content.Context

internal enum class DemoRole(val number: String, val password: String) {
    STUDENT("2026001", "1234"),
    STAFF("1001", "4321")
}

internal class DemoSession(context: Context) {
    private val preferences = context.getSharedPreferences("demo_session", Context.MODE_PRIVATE)

    val role: DemoRole?
        get() = DemoRole.entries.firstOrNull { it.name == preferences.getString("role", null) }

    fun signIn(role: DemoRole, number: String, password: String): Boolean {
        if (number != role.number || password != role.password) return false

        preferences.edit().putString("role", role.name).apply()
        return true
    }

    fun signOut() {
        preferences.edit().remove("role").apply()
    }
}
