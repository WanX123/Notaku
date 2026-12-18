package com.example.notaku.data

import com.example.notaku.data.model.Pesan
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/**
 * Pemetaan exception ke pesan yang ramah (slide 25-26 PPTX):
 * server selalu membalas {"success": false, "message": "..."} saat gagal,
 * jadi aplikasi cukup membaca satu kunci itu.
 */
fun Throwable.pesanRamah(): String = when (this) {
    is IOException -> "Tidak bisa terhubung ke server. Periksa koneksi & pastikan API berjalan."
    is HttpException -> {
        val body = try { response()?.errorBody()?.string() } catch (e: Exception) { null }
        val pesan = try { Gson().fromJson(body, Pesan::class.java)?.message } catch (e: Exception) { null }
        pesan?.takeIf { it.isNotBlank() } ?: "Terjadi kesalahan (kode ${code()})."
    }
    else -> "Terjadi kesalahan. Coba lagi."
}
