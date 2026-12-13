package com.example.sarvin_tia.data.api

import com.example.sarvin_tia.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface UserApiService {

    @Headers("Accept-Profile: mobile")
    @GET("users")
    suspend fun findUsers(
        @Header("apikey") apiKey: String,
        @Query("or") orFilter: String,
        @Query("select") columns: String = "id,nama,username,email,password,created_at"
    ): List<User>

    @Headers(
        "Accept-Profile: mobile",
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    @POST("users")
    suspend fun registerUser(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<List<User>>
}
