package com.example.sarvin_tia.data.api

import okhttp3.OkHttpClient
import okhttp3.Protocol
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    const val BASE_URL = "https://kniunrndsrirgpiamegq.supabase.co/rest/v1/"

    const val API_KEY = "sb_publishable_URtFp337MTOsc3cQeDrVng_OR9l13xl"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .addInterceptor { chain ->
                val token = Auth.prefs.getString("access", null) ?: throw java.io.IOException("Silakan masuk kembali")
                fun request(key:String) = chain.request().newBuilder()
                    .header("Accept-Profile","mobile")
                    .header("Content-Profile","mobile")
                    .header("Authorization","Bearer $key").header("apikey",API_KEY).build()
                val result = chain.proceed(request(token))
                if (result.code() != 401) result else {
                    result.close()
                    val fresh = Auth.renew(token) ?: throw java.io.IOException("Sesi berakhir. Keluar lalu masuk kembali.")
                    chain.proceed(request(fresh))
                }
            }
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val service: LatihanCustomApiService by lazy {
        retrofit.create(LatihanCustomApiService::class.java)
    }

    val cloud: CloudApi by lazy { retrofit.create(CloudApi::class.java) }
}