package com.example.sarvin_tia

import com.example.sarvin_tia.data.entity.Riwayat
import com.example.sarvin_tia.profil.DailyProgress
import java.time.LocalDate
import org.junit.Test
import org.junit.Assert.assertEquals

class DailyProgressTest {
    @Test fun onlyFinishedToday() {
        val row = Riwayat("Plank","19 Des 2026, 08:05",45,50,"plank")
        assertEquals(75,DailyProgress.seconds(listOf(row,row.copy(durasiDetik=30),
            row.copy(selesai=false),row.copy(waktu="18 Des 2026, 08:05")),LocalDate.of(2026,12,19)))
    }
}
