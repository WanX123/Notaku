package com.example.notaku.data

import com.example.notaku.data.model.ApiResponse
import com.example.notaku.data.model.AuthData
import com.example.notaku.data.model.LoginRequest
import com.example.notaku.data.model.RegisterRequest

/**
 * Koneksi dipisah dari endpoint (slide 5 PPTX).
 * Semua akses data lewat repository ini.
 */
class AuthRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun register(body: RegisterRequest): ApiResponse<AuthData> = api.register(body)

    suspend fun login(body: LoginRequest): ApiResponse<AuthData> = api.login(body)
}
