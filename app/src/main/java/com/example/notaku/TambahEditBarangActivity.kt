package com.example.notaku

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.BarangRequest
import com.example.notaku.data.model.Kategori
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityTambahEditBarangBinding
import kotlinx.coroutines.launch

class TambahEditBarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahEditBarangBinding
    private lateinit var session: SessionManager
    private var kategoriList: List<Kategori> = emptyList()
    private var selectedKategoriId: Int = 0
    private var editBarangId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTambahEditBarangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        binding.btnBack.setOnClickListener { finish() }

        editBarangId = intent.getIntExtra("id_barang", 0)
        if (editBarangId > 0) {
            binding.tvTitle.text = "Edit Barang"
            selectedKategoriId = intent.getIntExtra("id_kategori", 0)
            binding.etNamaBarang.setText(intent.getStringExtra("nama_barang").orEmpty())
            binding.etHargaJual.setText(intent.getIntExtra("harga_jual", 0).toString())
            binding.etStok.setText(intent.getIntExtra("stok", 0).toString())
            binding.etStokMinimum.setText(intent.getIntExtra("stok_minimum", 5).toString())
            binding.etSatuan.setText(intent.getStringExtra("satuan") ?: "pcs")
            binding.switchLacakStok.isChecked = intent.getIntExtra("lacak_stok", 1) == 1
            binding.btnHapusBarang.visibility = View.VISIBLE
            binding.btnHapusBarang.setOnClickListener {
                konfirmasiHapus()
            }
        } else {
            binding.etStokMinimum.setText("5")
        }

        muatKategori()

        binding.btnSimpanBarang.setOnClickListener {
            simpanBarang()
        }
    }

    private fun muatKategori() {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getKategori(session.bearerToken())
                if (res.success && !res.data.isNullOrEmpty()) {
                    kategoriList = res.data
                    if (selectedKategoriId == 0) {
                        selectedKategoriId = kategoriList.first().idKategori
                    }
                    renderKategoriChips()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TambahEditBarangActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderKategoriChips() {
        val container = binding.llKategoriContainer
        container.removeAllViews()
        val dp = resources.displayMetrics.density
        kategoriList.forEachIndexed { index, kat ->
            val isSelected = kat.idKategori == selectedKategoriId
            val tv = TextView(this).apply {
                text = kat.namaKategori
                textSize = 12f
                setPadding((14 * dp).toInt(), (8 * dp).toInt(), (14 * dp).toInt(), (8 * dp).toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (index > 0) marginStart = (8 * dp).toInt()
                }
                if (isSelected) {
                    setBackgroundResource(R.drawable.bg_card_selected)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                    setTypeface(null, Typeface.BOLD)
                } else {
                    setBackgroundResource(R.drawable.bg_card_rounded)
                    setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    setTypeface(null, Typeface.NORMAL)
                }
                setOnClickListener {
                    selectedKategoriId = kat.idKategori
                    renderKategoriChips()
                }
            }
            container.addView(tv)
        }
    }

    private fun simpanBarang() {
        val nama = binding.etNamaBarang.text.toString().trim()
        val hargaStr = binding.etHargaJual.text.toString().trim()
        val stokStr = binding.etStok.text.toString().trim()
        val stokMinStr = binding.etStokMinimum.text.toString().trim()
        val satuan = binding.etSatuan.text.toString().trim().ifEmpty { "pcs" }
        val lacakStok = if (binding.switchLacakStok.isChecked) 1 else 0

        val harga = hargaStr.toIntOrNull()
        val stok = stokStr.toIntOrNull() ?: 0
        val stokMin = stokMinStr.toIntOrNull() ?: 5

        when {
            selectedKategoriId <= 0 -> {
                Toast.makeText(this, "Kategori belum tersedia", Toast.LENGTH_SHORT).show()
                return
            }
            nama.isEmpty() -> {
                Toast.makeText(this, "Nama barang wajib diisi", Toast.LENGTH_SHORT).show()
                return
            }
            harga == null || harga < 0 -> {
                Toast.makeText(this, "Harga jual harus berupa angka valid", Toast.LENGTH_SHORT).show()
                return
            }
            stokMin < 0 -> {
                Toast.makeText(this, "Stok minimum tidak boleh negatif", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val btn = binding.btnSimpanBarang
        btn.isEnabled = false
        btn.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val req = BarangRequest(
                    idKategori = selectedKategoriId,
                    namaBarang = nama,
                    hargaJual = harga,
                    stok = stok.coerceAtLeast(0),
                    stokMinimum = stokMin.coerceAtLeast(0),
                    satuan = satuan,
                    lacakStok = lacakStok
                )
                val res = if (editBarangId > 0) {
                    RetrofitClient.api.updateBarang(session.bearerToken(), editBarangId, req)
                } else {
                    RetrofitClient.api.createBarang(session.bearerToken(), req)
                }
                if (res.success) {
                    Toast.makeText(
                        this@TambahEditBarangActivity,
                        res.message.ifEmpty { "Barang berhasil disimpan" },
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@TambahEditBarangActivity,
                        res.message.ifEmpty { "Gagal menyimpan barang" },
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TambahEditBarangActivity, e.pesanRamah(), Toast.LENGTH_LONG).show()
            } finally {
                btn.isEnabled = true
                btn.alpha = 1f
            }
        }
    }

    private fun konfirmasiHapus() {
        val nama = binding.etNamaBarang.text.toString().trim().ifEmpty { "barang ini" }
        AlertDialog.Builder(this)
            .setTitle("Hapus Barang")
            .setMessage("Yakin ingin menghapus $nama?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                hapusBarang()
            }
            .show()
    }

    private fun hapusBarang() {
        val btnHapus = binding.btnHapusBarang
        btnHapus.isEnabled = false
        btnHapus.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.deleteBarang(session.bearerToken(), editBarangId)
                if (res.success) {
                    Toast.makeText(
                        this@TambahEditBarangActivity,
                        res.message.ifEmpty { "Barang berhasil dihapus" },
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@TambahEditBarangActivity,
                        res.message.ifEmpty { "Gagal menghapus barang" },
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TambahEditBarangActivity, e.pesanRamah(), Toast.LENGTH_LONG).show()
            } finally {
                btnHapus.isEnabled = true
                btnHapus.alpha = 1f
            }
        }
    }
}
