package com.example.sarvin_tia.data.entity

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.sarvin_tia.R
import com.example.sarvin_tia.data.AppDatabase

// ===== ENTITY = TABEL "riwayat" (7 atribut) =====
@Entity(tableName = "riwayat")
data class Riwayat(
    val nama: String,
    val waktu: String,
    val durasiDetik: Int,
    val xp: Int,
    val gambar: String,   // nama file drawable, misalnya "plank"
    @ColumnInfo(defaultValue = "1") val selesai: Boolean = true,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)

// Mengubah nama gambar (String) menjadi id resource yang bisa dipakai ImageView
fun Riwayat.gambarResId(context: Context): Int {
    val id = context.resources.getIdentifier(gambar, "drawable", context.packageName)
    return if (id != 0) id else R.drawable.plank
}

object RiwayatData {

    // Data contoh yang dimasukkan sekali saja saat pertama kali membuka Riwayat
    private val contoh: List<Riwayat> = listOf(
        Riwayat("Tahan posisi papan", "Hari ini", 45, 50, "plank"),
        Riwayat("Jongkok tanpa beban", "Kemarin", 45, 50, "jongkok"),
        Riwayat("Lompat bintang", "2 hari lalu", 30, 50, "bintang"),
        Riwayat("Tekuk dorong", "3 hari lalu", 20, 50, "tekuk", selesai = false),
        Riwayat("Latihan otot", "4 hari lalu", 60, 60, "muscles"),
        Riwayat("Sesi gym", "5 hari lalu", 60, 70, "gym"),
        Riwayat("Tahan posisi papan", "6 hari lalu", 25, 50, "plank", selesai = false),
        Riwayat("Lompat bintang", "7 hari lalu", 30, 50, "bintang")
    )

    // Harus dipanggil dari thread background (dbExecutor)
    fun isiDataAwal(context: Context) {
        val pref = context.getSharedPreferences("FitLevelPref", Context.MODE_PRIVATE)
        if (pref.getBoolean("riwayat_seeded", false)) return

        // Dibalik supaya "Hari ini" mendapat id terbesar dan tampil paling atas
        AppDatabase.getInstance(context).riwayatDao().insertAll(contoh.reversed())
        pref.edit().putBoolean("riwayat_seeded", true).apply()
    }
}

data class Prestasi(
    val ikonRes: Int,
    val judul: String,
    val deskripsi: String,
    val terbuka: Boolean,
    val progress: Int
)

object PrestasiData {
    val list: List<Prestasi> = listOf(
        Prestasi(R.drawable.ic_flag, "Langkah awal", "Selesaikan latihan pertamamu", true, 100),
        Prestasi(R.drawable.ic_flame, "Membara", "Latihan 7 hari beruntun", true, 100),
        Prestasi(R.drawable.ic_walk, "Bintang langkah", "Capai total 50 rb langkah", true, 100),
        Prestasi(R.drawable.ic_bolt, "Naik tingkat", "Raih tingkat 10", true, 100),
        Prestasi(R.drawable.ic_nav_workout, "Tekad baja", "Selesaikan 30 latihan (24 / 30)", false, 80),
        Prestasi(R.drawable.ic_trophy, "Tak terhentikan", "Latihan 30 hari beruntun (7 / 30)", false, 23)
    )
}