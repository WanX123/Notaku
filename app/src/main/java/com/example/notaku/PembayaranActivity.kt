package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.example.notaku.databinding.ActivityPembayaranBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch

class PembayaranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPembayaranBinding
    private lateinit var session: SessionManager
    private var items: List<CartItem> = emptyList()
    private var diskon = 0
    private var total = 0
    private var namaPelanggan = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPembayaranBinding.inflate(layoutInflater)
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
        diskon = (intent.getIntExtra("diskon", 0)).coerceIn(0, subtotal)
        total = subtotal - diskon

        val totalQty = items.sumOf { it.qty }
        binding.tvTotalTagihan.text = formatRupiah(total)
        binding.tvInfoTagihan.text = "$totalQty barang • ${if (namaPelanggan.isBlank()) "Pelanggan Umum" else namaPelanggan}"

        binding.etUangDiterima.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                hitungKembalian()
            }
        })

        binding.btnBack.setOnClickListener { finish() }
        binding.optQris.setOnClickListener { bukaQris() }
        binding.btnKonfirmasiBayar.setOnClickListener {
            val uang = binding.etUangDiterima.text.toString().toIntOrNull() ?: 0
            if (uang < total) {
                Toast.makeText(this, "Uang diterima kurang dari total tagihan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            simpanNota("TUNAI", uang)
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

    private fun hitungKembalian() {
        val uang = binding.etUangDiterima.text.toString().toIntOrNull() ?: 0
        val kembali = (uang - total).coerceAtLeast(0)
        binding.tvKembalian.text = formatRupiah(kembali)
    }

    private fun bukaQris() {
        val intent = Intent(this, PembayaranQrisActivity::class.java).apply {
            putExtra("items_json", Gson().toJson(items))
            putExtra("nama_pelanggan", namaPelanggan)
            putExtra("diskon", diskon)
        }
        startActivity(intent)
    }

    private fun simpanNota(metode: String, uangDiterima: Int) {
        binding.btnKonfirmasiBayar.isEnabled = false
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.createNota(
                    session.bearerToken(),
                    NotaRequest(
                        namaPelanggan = namaPelanggan.ifBlank { null },
                        diskon = diskon,
                        metodePembayaran = metode,
                        uangDiterima = uangDiterima,
                        items = items.map { NotaItemRequest(it.idBarang, it.qty) }
                    )
                )
                if (res.success && res.data != null) {
                    val data = res.data
                    startActivity(
                        Intent(this@PembayaranActivity, BerhasilStrukActivity::class.java)
                            .putExtra("id_nota", data.idNota)
                            .putExtra("stok_menipis_json", Gson().toJson(data.stokMenipis))
                    )
                    finishAffinity()
                } else {
                    Toast.makeText(
                        this@PembayaranActivity,
                        res.message.ifBlank { "Gagal menyimpan nota" },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PembayaranActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnKonfirmasiBayar.isEnabled = true
            }
        }
    }
}
