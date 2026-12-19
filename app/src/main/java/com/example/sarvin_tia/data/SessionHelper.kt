package com.example.sarvin_tia.data

import android.content.Context
import com.example.sarvin_tia.data.model.User

/**
 * Mengelola sesi login (cookie lokal) di SharedPreferences "FitLevelPref".
 */
object SessionHelper {

    fun hapusSesi(context: Context) {
        com.example.sarvin_tia.DailyReminder.cancel(context)
        com.example.sarvin_tia.data.api.Auth.logout()
    }
}