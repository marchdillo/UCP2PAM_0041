package com.example.ucp2ternakku.network

import com.example.ucp2ternakku.model.HewanCreateUpdateResponse
import com.example.ucp2ternakku.model.HewanDeleteResponse
import com.example.ucp2ternakku.model.HewanDetailResponse
import com.example.ucp2ternakku.model.HewanListResponse
import com.example.ucp2ternakku.model.HewanRequest
import com.example.ucp2ternakku.model.LoginRequest
import com.example.ucp2ternakku.model.LoginResponse
import com.example.ucp2ternakku.model.RegisterRequest
import com.example.ucp2ternakku.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getHewanList(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanDetail(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanCreateUpdateResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanCreateUpdateResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<HewanDeleteResponse>
}
