package com.example.notaku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Bentuk bungkusan respons NotaKu API:
 * sukses  -> {"success": true,  "message": "...", "data": {...}}
 * gagal   -> {"success": false, "message": "..."}
 */
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null
)

data class Toko(
    @SerializedName("id_toko") val idToko: Int = 0,
    @SerializedName("nama_toko") val namaToko: String = "",
    @SerializedName("jenis_usaha") val jenisUsaha: String = "",
    @SerializedName("no_whatsapp") val no: String = ""
)

data class Pengaturan(
    @SerializedName("id_toko") val idToko: Int = 0,
    @SerializedName("tema_gelap") val temaGelap: Int = 0
)

/** Isi "data" untuk register & login. */
data class AuthData(
    @SerializedName("token") val token: String = "",
    @SerializedName("toko") val toko: Toko? = null,
    @SerializedName("pengaturan") val pengaturan: Pengaturan? = null
)

/** Cermin JSON error server: {"success": false, "message": "..."} */
data class Pesan(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = ""
)

/** Body register. */
data class RegisterRequest(
    @SerializedName("nama_toko") val namaToko: String,
    @SerializedName("jenis_usaha") val jenisUsaha: String,
    @SerializedName("no_whatsapp") val no: String,
    @SerializedName("pin") val pin: String,
    @SerializedName("alamat") val alamat: String?,
    @SerializedName("catatan_kaki_nota") val catatanKakiNota: String?
)

/** Body login. */
data class LoginRequest(
    @SerializedName("no_whatsapp") val no: String,
    @SerializedName("pin") val pin: String
)
