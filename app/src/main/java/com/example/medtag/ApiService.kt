package com.example.medtag

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class ScanRequest(val scan_data: String)
data class VerificationResponse(val status: String, val message: String)

interface ApiService {
    @POST("/verify")
    fun verifyDrug(@Body request: ScanRequest): Call<VerificationResponse>
}

object RetrofitClient {
    // IMPORTANT: Replace this with your Laptop's IP later (e.g. "http://192.168.1.5:8000/")
    private const val BASE_URL = "http://192.168.1.5:8000/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}