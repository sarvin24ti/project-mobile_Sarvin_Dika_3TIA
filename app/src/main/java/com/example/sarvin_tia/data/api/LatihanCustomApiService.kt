package com.example.sarvin_tia.data.api

import com.example.sarvin_tia.data.model.LatihanCustom
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface LatihanCustomApiService {

    @Headers("Accept-Profile: mobile")
    @GET("latihan_custom")
    suspend fun getLatihan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<LatihanCustom>

    @Headers("Content-Profile: mobile")
    @POST("latihan_custom")
    suspend fun addLatihan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("latihan_custom")
    suspend fun editLatihan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("latihan_custom")
    suspend fun deleteLatihan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}