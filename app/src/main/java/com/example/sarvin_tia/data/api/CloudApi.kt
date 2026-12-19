package com.example.sarvin_tia.data.api

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.sarvin_tia.data.AppDatabase
import com.example.sarvin_tia.data.entity.Riwayat
import retrofit2.Call
import retrofit2.http.*

data class Profile(val nama:String, val target:Int, val menit:Int, val pengingat:Boolean, val jam_pengingat:String)
data class Mission(val hari:String, val satu:Boolean, val dua:Boolean, val tiga:Boolean)
interface CloudApi {
    @GET("fit_profil?select=nama,menit,target,pengingat,jam_pengingat") fun profile():Call<List<Profile>>
    @Headers("Prefer: resolution=merge-duplicates")
    @POST("fit_profil") fun save(@Body data:Profile):Call<Unit>
    @GET("fit_misi") fun missions(@Query("hari") date:String):Call<List<Mission>>
    @Headers("Prefer: resolution=merge-duplicates")
    @POST("fit_misi") fun save(@Body data:Mission):Call<Unit>
    @GET("fit_riwayat?order=id.desc&limit=500") fun history(@Query("offset") offset:Int):Call<List<Riwayat>>
    @POST("fit_riwayat") fun insert(@Body data:Map<String,@JvmSuppressWildcards Any>):Call<Unit>
    @PATCH("fit_riwayat") fun update(@Query("id") id:String,@Body data:Map<String,@JvmSuppressWildcards Any>):Call<Unit>
    @DELETE("fit_riwayat") fun delete(@Query("id") id:String):Call<Unit>
}
object Cloud {
    val api get() = RetrofitClient.cloud
    fun <T> Call<T>.read():T = execute().let { check(it.isSuccessful); requireNotNull(it.body()) }
    fun Call<Unit>.write() { check(execute().isSuccessful) }
    fun getAll():List<Riwayat> {
        val rows = mutableListOf<Riwayat>()
        do {
            val page = api.history(rows.size).read()
            rows.addAll(page)
        } while (page.size == 500)
        return rows
    }
    fun insert(row:Riwayat) = api.insert(mapOf("nama" to row.nama, "waktu" to row.waktu,
        "durasiDetik" to row.durasiDetik,"xp" to row.xp,"gambar" to row.gambar,"selesai" to row.selesai)).write()
    fun update(row:Riwayat) = api.update("eq."+row.id,mapOf("nama" to row.nama,"selesai" to row.selesai)).write()
    fun delete(row:Riwayat) = api.delete("eq."+row.id).write()
    fun ui(action:()->Unit) { Handler(Looper.getMainLooper()).post { action() } }
    fun run(ctx:Context, failed:()->Unit = {}, action:Cloud.()->Unit) {
        val uid = Auth.prefs.getString("uid",null) ?: return
        AppDatabase.dbExecutor.execute {
            if (uid != Auth.prefs.getString("uid",null)) return@execute
            try { action() } catch (e:Exception) {
                ui {
                    Toast.makeText(ctx.applicationContext, "Permintaan Supabase gagal. Periksa koneksi dan sesi, lalu coba lagi.",Toast.LENGTH_LONG).show()
                    failed()
                }
            }
        }
    }
}
