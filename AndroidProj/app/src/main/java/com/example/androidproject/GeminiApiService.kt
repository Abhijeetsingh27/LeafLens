package com.example.androidproject

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

interface GeminiApiService {

    @POST
    suspend fun analyzeImage(
        @Url url: String,
        @Header("Authorization") auth: String?,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Map<String, @JvmSuppressWildcards Any>>
}
