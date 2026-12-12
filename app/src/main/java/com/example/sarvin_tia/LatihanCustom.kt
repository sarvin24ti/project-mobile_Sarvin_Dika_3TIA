package com.example.sarvin_tia.data.model

import com.google.gson.annotations.SerializedName

data class LatihanCustom(
    val id: Long,
    @SerializedName("nama_gerakan")
    val namaGerakan: String,
    val kategori: String,
    @SerializedName("detail_latihan")
    val detailLatihan: String,
    val xp: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)