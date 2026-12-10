package com.example.notaku.data

import com.example.notaku.data.model.AuthData
import android.content.Context

/**
 * Simpan token & data toko setelah register/login sukses.
 */
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("notaku_session", Context.MODE_PRIVATE)

    fun simpanSesi(data: AuthData) {
        prefs.edit().apply {
            putString(KEY_TOKEN, data.token)
            data.toko?.let {
                putInt(KEY_ID_TOKO, it.idToko)
                putString(KEY_NAMA_TOKO, it.namaToko)
                putString(KEY_JENIS_USAHA, it.jenisUsaha)
                putString(KEY_NO, it.no)
            }
            apply()
        }
    }

    val token: String? get() = prefs.getString(KEY_TOKEN, null)
    val idToko: Int get() = prefs.getInt(KEY_ID_TOKO, 0)
    val namaToko: String? get() = prefs.getString(KEY_NAMA_TOKO, null)

    fun bersihkan() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_ID_TOKO = "id_toko"
        private const val KEY_NAMA_TOKO = "nama_toko"
        private const val KEY_JENIS_USAHA = "jenis_usaha"
        private const val KEY_NO = "no_"
    }
}
