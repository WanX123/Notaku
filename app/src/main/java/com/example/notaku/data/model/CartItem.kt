package com.example.notaku.data.model

import com.google.gson.annotations.SerializedName

/** Barang yang sudah dipilih di keranjang sebelum nota dibuat. */
data class CartItem(
    @SerializedName("id_barang") val idBarang: Int,
    @SerializedName("nama_barang") val namaBarang: String,
    @SerializedName("harga_jual") val hargaJual: Int,
    @SerializedName("qty") val qty: Int,
    @SerializedName("satuan") val satuan: String = "pcs"
)
