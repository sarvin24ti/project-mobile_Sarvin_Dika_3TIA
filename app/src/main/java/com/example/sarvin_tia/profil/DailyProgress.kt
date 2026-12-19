package com.example.sarvin_tia.profil

import com.example.sarvin_tia.data.entity.Riwayat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.text.SimpleDateFormat

object DailyProgress {
    fun seconds(rows: List<Riwayat>, day: LocalDate): Int {
        // Use the same Indonesian date format as DetailActivity.
        val date = java.util.Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant())
        val prefix = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(date) + ","
        return rows.filter { it.selesai && it.waktu.startsWith(prefix) }.sumOf { it.durasiDetik }
    }
}
