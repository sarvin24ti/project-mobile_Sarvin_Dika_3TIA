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

data class Prestasi(
    val ikonRes: Int,
    val judul: String,
    val deskripsi: String,
    val terbuka: Boolean,
    val progress: Int
)

object PrestasiData {
    fun from(rows:List<Riwayat>):List<Prestasi> {
        val done = rows.filter { it.selesai }
        val xp = done.sumOf { it.xp }
        fun badge(icon:Int, title:String, unit:String, value:Int, goal:Int) =
            Prestasi(icon,title,"$value / $goal $unit",value >= goal,(value*100/goal).coerceAtMost(100))
        return listOf(
            badge(R.drawable.ic_flag,"Langkah awal","latihan selesai",done.size,1),
            badge(R.drawable.ic_flame,"Membara","latihan selesai",done.size,7),
            badge(R.drawable.ic_walk,"Variasi gerak","jenis latihan",done.map { it.nama }.distinct().size,3),
            badge(R.drawable.ic_bolt,"Naik tingkat","XP latihan",xp,1500),
            badge(R.drawable.ic_nav_workout,"Tekad baja","latihan selesai",done.size,30),
            badge(R.drawable.ic_trophy,"Tak terhentikan","menit latihan",done.sumOf { it.durasiDetik }/60,60))
    }
}