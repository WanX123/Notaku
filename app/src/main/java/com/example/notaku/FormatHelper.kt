package com.example.notaku

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun formatRupiah(nominal: Int): String {
    val nf = NumberFormat.getInstance(Locale("id", "ID"))
    return "Rp ${nf.format(nominal)}"
}

fun formatTanggalNota(raw: String): String {
    if (raw.isBlank()) return "-"
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val output = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale("id", "ID"))
        val tanggal = input.parse(raw)
        if (tanggal != null) output.format(tanggal) else raw
    } catch (_: Exception) {
        raw
    }
}
