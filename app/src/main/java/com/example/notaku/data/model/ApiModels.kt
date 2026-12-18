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
    @SerializedName("no_whatsapp") val no: String = "",
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("catatan_kaki_nota") val catatanKakiNota: String? = null,
    @SerializedName("logo_path") val logoPath: String? = null,
    @SerializedName("qris_image_path") val qrisImagePath: String? = null,
    @SerializedName("logo_updated_at") val logoUpdatedAt: String? = null,
    @SerializedName("qris_updated_at") val qrisUpdatedAt: String? = null
)

data class Pengaturan(
    @SerializedName("id_toko") val idToko: Int = 0,
    @SerializedName("tema_gelap") val temaGelap: Int = 0,
    @SerializedName("cetak_logo") val cetakLogo: Int = 1,
    @SerializedName("nama_printer_terakhir") val namaPrinterTerakhir: String? = null,
    @SerializedName("mac_address_printer") val macAddressPrinter: String? = null,
    @SerializedName("ukuran_kertas") val ukuranKertas: String? = "58mm",
    @SerializedName("jumlah_salinan") val jumlahSalinan: Int = 1,
    @SerializedName("notif_stok") val notifStok: Int = 0,
    @SerializedName("jam_notif_stok") val jamNotifStok: String? = "08:00:00"
)

data class Kategori(
    @SerializedName("id_kategori") val idKategori: Int = 0,
    @SerializedName("nama_kategori") val namaKategori: String = ""
)

data class Barang(
    @SerializedName("id_barang") val idBarang: Int = 0,
    @SerializedName("id_kategori") val idKategori: Int = 0,
    @SerializedName("nama_kategori") val namaKategori: String = "",
    @SerializedName("nama_barang") val namaBarang: String = "",
    @SerializedName("harga_jual") val hargaJual: Int = 0,
    @SerializedName("stok") val stok: Int = 0,
    @SerializedName("stok_minimum") val stokMinimum: Int = 5,
    @SerializedName("satuan") val satuan: String = "pcs",
    @SerializedName("lacak_stok") val lacakStok: Int = 1
)

data class BarangRequest(
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("nama_barang") val namaBarang: String,
    @SerializedName("harga_jual") val hargaJual: Int,
    @SerializedName("stok") val stok: Int,
    @SerializedName("stok_minimum") val stokMinimum: Int = 5,
    @SerializedName("satuan") val satuan: String,
    @SerializedName("lacak_stok") val lacakStok: Int
)

data class UpdateTokoRequest(
    @SerializedName("nama_toko") val namaToko: String,
    @SerializedName("jenis_usaha") val jenisUsaha: String,
    @SerializedName("alamat") val alamat: String?,
    @SerializedName("catatan_kaki_nota") val catatanKakiNota: String?,
    @SerializedName("pin") val pin: String? = null
)

data class UpdatePengaturanRequest(
    @SerializedName("cetak_logo") val cetakLogo: Int? = null,
    @SerializedName("nama_printer_terakhir") val namaPrinterTerakhir: String? = null,
    @SerializedName("ukuran_kertas") val ukuranKertas: String? = null,
    @SerializedName("notif_stok") val notifStok: Int? = null,
    @SerializedName("jam_notif_stok") val jamNotifStok: String? = null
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

/** Satu baris barang yang dikirim saat membuat nota. */
data class NotaItemRequest(
    @SerializedName("id_barang") val idBarang: Int,
    @SerializedName("qty") val qty: Int
)

/** Body POST /nota. */
data class NotaRequest(
    @SerializedName("nama_pelanggan") val namaPelanggan: String?,
    @SerializedName("diskon") val diskon: Int,
    @SerializedName("metode_pembayaran") val metodePembayaran: String,
    @SerializedName("uang_diterima") val uangDiterima: Int,
    @SerializedName("items") val items: List<NotaItemRequest>
)

/** Isi "data" dari respons POST /nota. */
data class NotaCreated(
    @SerializedName("id_nota") val idNota: Int = 0,
    @SerializedName("nomor_nota") val nomorNota: String = "",
    @SerializedName("subtotal") val subtotal: Int = 0,
    @SerializedName("diskon") val diskon: Int = 0,
    @SerializedName("total_bayar") val totalBayar: Int = 0,
    @SerializedName("kembalian") val kembalian: Int = 0,
    @SerializedName("stok_menipis") val stokMenipis: List<StokMenipisItem> = emptyList()
)

data class StokMenipisItem(
    @SerializedName("id_barang") val idBarang: Int = 0,
    @SerializedName("nama_barang") val namaBarang: String = "",
    @SerializedName("stok") val stok: Int = 0,
    @SerializedName("stok_minimum") val stokMinimum: Int = 0,
    @SerializedName("satuan") val satuan: String = "pcs"
)

/** Satu baris detail nota dari GET /nota/{id}. */
data class NotaItem(
    @SerializedName("id_detail") val idDetail: Int = 0,
    @SerializedName("id_nota") val idNota: Int = 0,
    @SerializedName("id_barang") val idBarang: Int = 0,
    @SerializedName("qty") val qty: Int = 0,
    @SerializedName("nama_barang_snapshot") val namaBarang: String = "",
    @SerializedName("harga_satuan_snapshot") val hargaSatuan: Int = 0,
    @SerializedName("subtotal_item") val subtotalItem: Int = 0
)

/** Nota lengkap dari GET /nota/{id}. */
data class Nota(
    @SerializedName("id_nota") val idNota: Int = 0,
    @SerializedName("id_toko") val idToko: Int = 0,
    @SerializedName("nomor_nota") val nomorNota: String = "",
    @SerializedName("tanggal_transaksi") val tanggalTransaksi: String = "",
    @SerializedName("nama_pelanggan") val namaPelanggan: String? = null,
    @SerializedName("subtotal") val subtotal: Int = 0,
    @SerializedName("diskon") val diskon: Int = 0,
    @SerializedName("total_bayar") val totalBayar: Int = 0,
    @SerializedName("metode_pembayaran") val metodePembayaran: String = "",
    @SerializedName("uang_diterima") val uangDiterima: Int = 0,
    @SerializedName("kembalian") val kembalian: Int = 0,
    @SerializedName("items") val items: List<NotaItem> = emptyList()
)

/** Ringkasan pada respons GET /nota. */
data class NotaRingkasan(
    @SerializedName("total_nota") val totalNota: Int = 0,
    @SerializedName("total_omzet") val totalOmzet: Int = 0,
    @SerializedName("total_barang") val totalBarang: Int = 0
)

/** Isi "data" dari respons GET /nota (daftar + ringkasan). */
data class NotaListData(
    @SerializedName("ringkasan") val ringkasan: NotaRingkasan = NotaRingkasan(),
    @SerializedName("items") val items: List<Nota> = emptyList()
)
