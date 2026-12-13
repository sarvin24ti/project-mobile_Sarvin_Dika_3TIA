package com.example.sarvin_tia.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.sarvin_tia.data.dao.RiwayatDao
import com.example.sarvin_tia.data.entity.Riwayat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Database(entities = [Riwayat::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun riwayatDao(): RiwayatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Semua operasi database dijalankan di thread ini (tidak boleh di thread utama)
        val dbExecutor: ExecutorService = Executors.newSingleThreadExecutor()

        // Migrasi versi 1 ke 2: menambah kolom "selesai"
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE riwayat ADD COLUMN selesai INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitlevel.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}