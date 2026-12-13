package com.example.sarvin_tia.data

import android.content.Context
import com.example.sarvin_tia.data.model.User

/**
 * Mengelola sesi login (cookie lokal) di SharedPreferences "FitLevelPref".
 */
object SessionHelper {

    private const val PREF_NAME = "FitLevelPref"

    fun simpanSesi(context: Context, user: User) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("isLogin", true)
            .putLong("user_id", user.id)
            .putString("username", user.username)
            .putString("nama", user.nama)
            .putString("email", user.email)
            .putString("profil_nama", user.nama)
            .apply()
    }

    fun hapusSesi(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("isLogin", false)
            .remove("user_id")
            .remove("username")
            .remove("nama")
            .remove("email")
            .apply()
    }
}
