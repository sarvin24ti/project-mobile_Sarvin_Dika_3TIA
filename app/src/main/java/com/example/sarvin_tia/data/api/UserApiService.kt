package com.example.sarvin_tia.data.api

import android.app.Application
import android.content.SharedPreferences
import retrofit2.http.*
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response

data class Account(val id:String, val email:String, val user_metadata:Map<String,Any>?)
data class Session(val access_token:String?, val refresh_token:String?, val user:Account?)
interface UserApiService {
    @POST("signup")
    suspend fun signup(@Body data:Map<String,@JvmSuppressWildcards Any>): Response<Session>
    @POST("token?grant_type=password")
    suspend fun login(@Body data:Map<String,String>): Response<Session>
    @POST("token?grant_type=refresh_token")
    fun refresh(@Body data:Map<String,String>): Call<Session>
}

class FitApp: Application() {
    override fun onCreate() {
        super.onCreate()
        Auth.prefs = getSharedPreferences("FitLevelPref", MODE_PRIVATE)
        if (!Auth.prefs.contains("access")) Auth.prefs.edit().putBoolean("isLogin", false).apply()
    }
}

object Auth {
    lateinit var prefs:SharedPreferences
    val api:UserApiService by lazy {
        Retrofit.Builder().baseUrl(RetrofitClient.BASE_URL.substringBefore("rest/v1/")+"auth/v1/")
            .client(okhttp3.OkHttpClient.Builder().addInterceptor { chain ->
                chain.proceed(chain.request().newBuilder().header("apikey", RetrofitClient.API_KEY).build())
            }.build()).addConverterFactory(GsonConverterFactory.create()).build()
            .create(UserApiService::class.java)
    }

    @Synchronized fun save(session:Session) {
        previous = null
        val user = requireNotNull(session.user)
        val name = user.user_metadata?.get("nama") as? String ?: user.email.substringBefore("@")
        prefs.edit().clear().putString("access", requireNotNull(session.access_token))
            .putString("refresh", requireNotNull(session.refresh_token))
            .putString("uid", user.id).putString("nama", name).putString("email", user.email)
            .putBoolean("isLogin", true).apply()
    }

    private var previous:String? = null
    @Synchronized fun renew(old:String):String? {
        val current = prefs.getString("access",null) ?: return null
        if (current != old) return if (previous == old) current else null
        val refresh = prefs.getString("refresh",null) ?: return null
        val result = api.refresh(mapOf("refresh_token" to refresh)).execute()
        val session = result.body() ?: return null
        previous = old
        prefs.edit().putString("access",session.access_token).putString("refresh",session.refresh_token).apply()
        return session.access_token
    }
    @Synchronized fun logout() { previous = null; prefs.edit().clear().apply() }
}
