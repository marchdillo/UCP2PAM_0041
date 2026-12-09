package com.example.ucp2ternakku.repository

import android.content.Context
import com.example.ucp2ternakku.model.ApiErrorResponse
import com.example.ucp2ternakku.model.Hewan
import com.example.ucp2ternakku.model.HewanRequest
import com.example.ucp2ternakku.model.LoginRequest
import com.example.ucp2ternakku.model.LoginResponse
import com.example.ucp2ternakku.model.RegisterRequest
import com.example.ucp2ternakku.model.RegisterResponse
import com.example.ucp2ternakku.network.RetrofitClient
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class TernakRepository(context: Context) {

    private val apiService = RetrofitClient.getApiService(context)
    private val gson = RetrofitClient.getGson()

    suspend fun register(request: RegisterRequest): Result<RegisterResponse> {
        return safeApiCall { apiService.register(request) }
    }

    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return safeApiCall { apiService.login(request) }
    }

    suspend fun getHewanList(): Result<List<Hewan>> {
        return safeApiCall { apiService.getHewanList() }.map { response ->
            response.data ?: emptyList()
        }
    }

    suspend fun getHewanDetail(id: Int): Result<Hewan> {
        return safeApiCall { apiService.getHewanDetail(id) }.mapCatching { response ->
            response.data ?: throw Exception("Data hewan tidak ditemukan")
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return safeApiCall { apiService.createHewan(request) }.mapCatching { response ->
            response.data ?: throw Exception("Gagal membuat data hewan")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return safeApiCall { apiService.updateHewan(id, request) }.mapCatching { response ->
            response.data ?: throw Exception("Gagal memperbarui data hewan")
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return safeApiCall { apiService.deleteHewan(id) }.map { response ->
            response.message
        }
    }

    private suspend inline fun <reified T> safeApiCall(
        crossinline call: suspend () -> Response<T>
    ): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response kosong dari server"))
                }
            } else {
                val message = parseErrorMessage(response)
                Result.failure(Exception(message))
            }
        } catch (e: HttpException) {
            val message = parseHttpException(e)
            Result.failure(Exception(message))
        } catch (e: IOException) {
            Result.failure(Exception(e.message ?: "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        val default = "Terjadi kesalahan (${response.code()})"
        return try {
            val errorBody = response.errorBody()?.string()
            if (errorBody.isNullOrBlank()) return default
            val error = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            error?.message ?: default
        } catch (e: Exception) {
            default
        }
    }

    private fun parseHttpException(e: HttpException): String {
        val default = "Terjadi kesalahan (${e.code()})"
        return try {
            val errorBody = e.response()?.errorBody()?.string()
            if (errorBody.isNullOrBlank()) return default
            val error = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            error?.message ?: default
        } catch (e: Exception) {
            default
        }
    }
}
