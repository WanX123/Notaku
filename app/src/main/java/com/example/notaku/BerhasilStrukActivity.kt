package com.example.notaku

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.Nota
import com.example.notaku.data.model.NotaItem
import com.example.notaku.data.model.StokMenipisItem
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityBerhasilStrukBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch

class BerhasilStrukActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBerhasilStrukBinding
    private lateinit var session: SessionManager
    private var stokMenipis: List<StokMenipisItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBerhasilStrukBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        val idNota = intent.getIntExtra("id_nota", 0)
        if (idNota <= 0) {
            Toast.makeText(this, "Data nota tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bacaStokMenipis()

        binding.btnCetakStruk.setOnClickListener {
            startActivity(Intent(this, CetakPrinterActivity::class.java))
        }
        binding.btnKembaliBeranda.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()
        }

        muatNota(idNota)
    }

    private fun bacaStokMenipis() {
        val json = intent.getStringExtra("stok_menipis_json")
        stokMenipis = if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<StokMenipisItem>>() {}.type
                Gson().fromJson<List<StokMenipisItem>>(json, type) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }
        if (stokMenipis.isNotEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Stok Menipis")
                .setMessage(
                    stokMenipis.joinToString("\n") {
                        "${it.namaBarang}: ${it.stok} ${it.satuan} (min. ${it.stokMinimum})"
                    }
                )
                .setPositiveButton("Kelola Barang") { _, _ ->
                    startActivity(
                        Intent(this, KelolaBarangActivity::class.java)
                            .putExtra("filter_stok_menipis", true)
                    )
                }
                .setNegativeButton("Tutup", null)
                .show()
        }
    }

    private fun muatNota(idNota: Int) {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getNota(session.bearerToken(), idNota)
                val nota = res.data
                if (!res.success || nota == null) {
                    Toast.makeText(
                        this@BerhasilStrukActivity,
                        res.message.ifBlank { "Gagal memuat nota" },
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                renderNota(nota)
                muatToko()
            } catch (e: Exception) {
                Toast.makeText(this@BerhasilStrukActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun muatToko() {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getToko(session.bearerToken())
                val toko = res.data ?: return@launch
                binding.tvNamaTokoStruk.text = toko.namaToko
                binding.tvAlamatToko.text = listOfNotNull(
                    toko.alamat?.takeIf { it.isNotBlank() },
                    toko.no.takeIf { it.isNotBlank() }?.let { "Telp: $it" }
                ).joinToString("\n")
            } catch (_: Exception) {
                binding.tvNamaTokoStruk.text = session.namaToko ?: "Toko"
            }
        }
    }

    private fun renderNota(nota: Nota) {
        binding.tvSubJudul.text = "Transaksi ${nota.nomorNota} telah tersimpan"
        binding.tvNoNota.text = nota.nomorNota
        binding.tvPelanggan.text = nota.namaPelanggan?.takeIf { it.isNotBlank() } ?: "Pelanggan Umum"
        binding.tvTotalStruk.text = formatRupiah(nota.totalBayar)
        renderItems(nota.items)
    }

    private fun renderItems(items: List<NotaItem>) {
        val container = binding.llItemStruk
        container.removeAllViews()
        val dp = resources.displayMetrics.density

        items.forEachIndexed { index, item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (index > 0) {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = (6 * dp).toInt() }
                }
            }

            val tvNama = TextView(this).apply {
                text = "${item.namaBarang} (${item.qty}x)"
                textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tvSubtotal = TextView(this).apply {
                text = formatRupiah(item.subtotalItem)
                textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            }

            row.addView(tvNama)
            row.addView(tvSubtotal)
            container.addView(row)
        }

        if (items.isEmpty()) {
            val tvKosong = TextView(this).apply {
                text = "Tidak ada rincian barang"
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                setTypeface(null, Typeface.ITALIC)
            }
            container.addView(tvKosong)
        }
    }
}
