package com.example.sarvin_tia

import com.example.sarvin_tia.data.entity.*
import org.junit.Test
import org.junit.Assert.*

class PrestasiTest {
    private val row = Riwayat("Plank","hari ini",120,50,"plank")
    @Test fun kosong() = assertTrue(PrestasiData.from(emptyList()).all { it.progress == 0 })
    @Test fun batal() = assertFalse(PrestasiData.from(listOf(row.copy(selesai=false))).any { it.terbuka })
    @Test fun pertama() = assertEquals(1,PrestasiData.from(listOf(row)).count { it.terbuka })
    @Test fun variasi() = assertTrue(PrestasiData.from(List(3){row.copy(nama="Gerak $it")})[2].terbuka)
    @Test fun batas() {
        val badges = PrestasiData.from(List(31){row})
        assertEquals(5,badges.count { it.terbuka })
        assertTrue(badges.all { it.progress in 0..100 })
    }
}
