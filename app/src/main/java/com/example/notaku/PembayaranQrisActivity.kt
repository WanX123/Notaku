package com.example.notaku

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.CartItem
import com.example.notaku.data.model.NotaItemRequest
import com.example.notaku.data.model.NotaRequest
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityPembayaranQrisBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class PembayaranQrisActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPembayaranQrisBinding
    private lateinit var session: SessionManager
    private var items: List<CartItem> = emptyList()
    private var diskon = 0
    private var total = 0
    private var namaPelanggan = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPembayaranQrisBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        items = bacaItems()
        if (items.isEmpty()) {
            Toast.makeText(this, "Data barang tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        namaPelanggan = intent.getStringExtra("nama_pelanggan").orEmpty().trim()
        val subtotal = items.sumOf { it.hargaJual * it.qty }
        diskon = intent.getIntExtra("diskon", 0).coerceIn(0, subtotal)
        total = subtotal - diskon

        binding.tvNamaTokoQris.text = session.namaToko ?: "Toko"
        binding.tvTotalQris.text = formatRupiah(total)
        binding.tvInfoQris.text = "Menunggu pembayaran QRIS"

        muatGambarQris()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnCekStatusQris.setOnClickListener {
            simpanNota()
        }
    }

    private fun bacaItems(): List<CartItem> {
        val json = intent.getStringExtra("items_json") ?: return emptyList()
        return try {
            val type = object : TypeToken<List<CartItem>>() {}.type
            Gson().fromJson<List<CartItem>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun muatGambarQris() {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getToko(session.bearerToken())
                val path = res.data?.qrisImagePath
                if (path.isNullOrBlank()) {
                    binding.tvInfoQris.text = "Gambar QRIS belum diunggah di Profil Toko"
                    return@launch
                }

                val url = RetrofitClient.BASE_URL.removeSuffix("api/").trimEnd('/') +
                    "/" + path.trimStart('/')
                val bitmap = withContext(Dispatchers.IO) {
                    try {
                        URL(url).openStream().use { BitmapFactory.decodeStream(it) }
                    } catch (_: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    binding.ivQris.setImageBitmap(bitmap)
                    binding.tvInfoQris.text = "Scan dan bayar sesuai total di atas"
                } else {
                    binding.tvInfoQris.text = "Gagal memuat gambar QRIS"
                }
            } catch (_: Exception) {
                binding.tvInfoQris.text = "Gagal memuat data QRIS"
            }
        }
    }

    private fun simpanNota() {
        binding.btnCekStatusQris.isEnabled = false
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.createNota(
                    session.bearerToken(),
                    NotaRequest(
                        namaPelanggan = namaPelanggan.ifBlank { null },
                        diskon = diskon,
                        metodePembayaran = "QRIS",
                        uangDiterima = total,
                        items = items.map { NotaItemRequest(it.idBarang, it.qty) }
                    )
                )
                if (res.success && res.data != null) {
                    val data = res.data
                    startActivity(
                        Intent(this@PembayaranQrisActivity, BerhasilStrukActivity::class.java)
                            .putExtra("id_nota", data.idNota)
                            .putExtra("stok_menipis_json", Gson().toJson(data.stokMenipis))
                    )
                    finishAffinity()
                } else {
                    Toast.makeText(
                        this@PembayaranQrisActivity,
                        res.message.ifBlank { "Gagal menyimpan nota" },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PembayaranQrisActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnCekStatusQris.isEnabled = true
            }
        }
    }
}
