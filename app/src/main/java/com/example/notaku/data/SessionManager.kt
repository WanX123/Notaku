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
            data.pengaturan?.let {
                putInt(KEY_NOTIF_STOK, it.notifStok)
                putString(KEY_JAM_NOTIF_STOK, it.jamNotifStok)
            }
            apply()
        }
    }

    val token: String? get() = prefs.getString(KEY_TOKEN, null)
    val idToko: Int get() = prefs.getInt(KEY_ID_TOKO, 0)
    val namaToko: String? get() = prefs.getString(KEY_NAMA_TOKO, null)
    val jenisUsaha: String? get() = prefs.getString(KEY_JENIS_USAHA, null)
    val noWhatsapp: String? get() = prefs.getString(KEY_NO, null)

    fun bearerToken(): String = "Bearer ${token.orEmpty()}"

    fun updateProfilToko(namaToko: String, jenisUsaha: String) {
        prefs.edit().apply {
            putString(KEY_NAMA_TOKO, namaToko)
            putString(KEY_JENIS_USAHA, jenisUsaha)
            apply()
        }
    }

    val namaPrinter: String get() = prefs.getString(KEY_NAMA_PRINTER, null) ?: "RPP02N Thermal"
    val ukuranKertas: String get() = prefs.getString(KEY_UKURAN_KERTAS, null) ?: "58mm"

    val notifStok: Int get() = prefs.getInt(KEY_NOTIF_STOK, 0)
    val jamNotifStok: String get() = prefs.getString(KEY_JAM_NOTIF_STOK, null) ?: "08:00:00"

    fun simpanNotifStok(aktif: Boolean, jam: String) {
        prefs.edit().apply {
            putInt(KEY_NOTIF_STOK, if (aktif) 1 else 0)
            putString(KEY_JAM_NOTIF_STOK, jam)
            apply()
        }
    }

    fun simpanJamNotifStok(jam: String) {
        prefs.edit().putString(KEY_JAM_NOTIF_STOK, jam).apply()
    }

    fun simpanPrinter(namaPrinter: String, ukuranKertas: String) {
        prefs.edit().apply {
            putString(KEY_NAMA_PRINTER, namaPrinter)
            putString(KEY_UKURAN_KERTAS, ukuranKertas)
            apply()
        }
    }

    fun bersihkan() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_ID_TOKO = "id_toko"
        private const val KEY_NAMA_TOKO = "nama_toko"
        private const val KEY_JENIS_USAHA = "jenis_usaha"
        private const val KEY_NO = "no_"
        private const val KEY_NAMA_PRINTER = "nama_printer"
        private const val KEY_UKURAN_KERTAS = "ukuran_kertas"
        private const val KEY_NOTIF_STOK = "notif_stok"
        private const val KEY_JAM_NOTIF_STOK = "jam_notif_stok"
    }
}
