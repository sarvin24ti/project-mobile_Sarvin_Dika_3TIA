package com.example.sarvin_tia.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Long = 0,
    val nama: String,
    val username: String,
    val email: String,
    val password: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null
)
