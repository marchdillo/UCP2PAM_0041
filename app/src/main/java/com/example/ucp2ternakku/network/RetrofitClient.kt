package com.example.ucp2ternakku.network

import android.content.Context
import com.example.ucp2ternakku.data.TokenManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    fun getGson(): Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd")
        .create()

    fun getApiService(context: Context): ApiService {
        val tokenManager = TokenManager(context)

        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            if (request.header("Authorization") != null) {
                return@Interceptor chain.proceed(request)
            }
            val token = runBlocking { tokenManager.token.first() }
            val newRequest = request.newBuilder()
                .apply {
                    if (!token.isNullOrBlank()) {
                        addHeader("Authorization", "Bearer $token")
                    }
                }
                .build()
            chain.proceed(newRequest)
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(getGson()))
            .build()
            .create(ApiService::class.java)
    }
}
