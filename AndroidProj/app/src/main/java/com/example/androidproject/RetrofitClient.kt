package com.example.androidproject

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// ------------------------
// GEMINI RETROFIT CLIENT
// ------------------------
object RetrofitClient {

    // Base URL for Gemini API
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    // Retrofit instance with logging
    val instance: Retrofit by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }
}

// ------------------------
// BACKEND RETROFIT CLIENT (FOR SIGNUP / LOGIN)
// ------------------------
object BackendRetrofitClient {

    private const val BASE_URL =
        "https://ai-plant-pesticide-sprinkler-system.onrender.com/api/v1/"

    val instance: ApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}
