package com.example.ucp2ternakku.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @field:SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @field:SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>? = null
)

data class HewanDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

data class HewanCreateUpdateResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

data class HewanDeleteResponse(
    val success: Boolean,
    val message: String
)

data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null
)
