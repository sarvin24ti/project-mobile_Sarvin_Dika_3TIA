package com.example.sarvin_tia.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.sarvin_tia.data.entity.Riwayat

@Dao
interface RiwayatDao {

    @Insert
    fun insert(riwayat: Riwayat)

    @Insert
    fun insertAll(daftar: List<Riwayat>)

    @Query("SELECT * FROM riwayat ORDER BY id DESC")
    fun getAll(): List<Riwayat>

    @Update
    fun update(riwayat: Riwayat)

    @Delete
    fun delete(riwayat: Riwayat)

    // Hanya latihan yang berstatus selesai yang dihitung
    @Query("SELECT COUNT(*) FROM riwayat WHERE selesai = 1")
    fun jumlah(): Int

    @Query("SELECT COALESCE(SUM(xp), 0) FROM riwayat WHERE selesai = 1")
    fun totalXp(): Int
}