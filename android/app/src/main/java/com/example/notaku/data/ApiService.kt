package com.example.notaku.data

import com.example.notaku.data.model.ApiResponse
import com.example.notaku.data.model.AuthData
import com.example.notaku.data.model.LoginRequest
import com.example.notaku.data.model.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Setiap tombol di aplikasi berpasangan dengan satu method HTTP.
 * Fungsi suspend dipanggil dari coroutine.
 */
interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<AuthData>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthData>
}
