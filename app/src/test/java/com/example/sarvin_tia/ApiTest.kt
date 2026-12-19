package com.example.sarvin_tia

import com.example.sarvin_tia.data.api.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiTest {
    @Test fun validateAllEndpoints() {
        val retrofit = Retrofit.Builder().baseUrl("https://example.invalid/")
            .addConverterFactory(GsonConverterFactory.create()).validateEagerly(true).build()
        retrofit.create(UserApiService::class.java)
        retrofit.create(CloudApi::class.java)
        retrofit.create(LatihanCustomApiService::class.java)
    }
}
