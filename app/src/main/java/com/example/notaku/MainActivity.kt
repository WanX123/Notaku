package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.Nota
import com.example.notaku.data.model.NotaRingkasan
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityMainBinding
import com.example.notaku.databinding.ItemRiwayatNotaBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager
    private var muatJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        NotifikasiStokScheduler.sync(this, session)
        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.BERANDA)
        tampilkanNamaToko()

        binding.btnHeaderAkun.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
            finish()
        }
        binding.btnQuickBuatNota.setOnClickListener {
            startActivity(Intent(this, PilihBarangActivity::class.java))
        }
        binding.btnQuickBarang.setOnClickListener {
            startActivity(Intent(this, KelolaBarangActivity::class.java))
            finish()
        }
        binding.btnQuickRiwayat.setOnClickListener {
            startActivity(Intent(this, RiwayatNotaActivity::class.java))
            finish()
        }
        binding.btnQuickPrinter.setOnClickListener {
            startActivity(Intent(this, CetakPrinterActivity::class.java))
        }
        binding.tvLihatSemua.setOnClickListener {
            startActivity(Intent(this, RiwayatNotaActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanNamaToko()
        muatDashboard()
    }

    private fun tampilkanNamaToko() {
        val namaToko = session.namaToko
        if (!namaToko.isNullOrBlank()) {
            binding.tvNamaToko.text = namaToko
        }
    }

    private fun muatDashboard() {
        muatJob?.cancel()
        muatJob = lifecycleScope.launch {
            try {
                val resHari = RetrofitClient.api.getNotaList(
                    session.bearerToken(),
                    periode = "hari"
                )
                if (resHari.success) {
                    val ringkasan = resHari.data?.ringkasan ?: NotaRingkasan()
                    binding.tvPenjualanHariIni.text = formatRupiah(ringkasan.totalOmzet)
                    binding.tvTotalNota.text = ringkasan.totalNota.toString()
                    binding.tvBarangTerjual.text = ringkasan.totalBarang.toString()
                }

                val resTerakhir = RetrofitClient.api.getNotaList(session.bearerToken())
                if (resTerakhir.success) {
                    renderTransaksiTerakhir(resTerakhir.data?.items.orEmpty().take(3))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderTransaksiTerakhir(items: List<Nota>) {
        val container = binding.llTransaksiTerakhir
        container.removeAllViews()

        if (items.isEmpty()) {
            container.visibility = View.GONE
            binding.tvEmptyTransaksi.visibility = View.VISIBLE
            return
        }

        binding.tvEmptyTransaksi.visibility = View.GONE
        container.visibility = View.VISIBLE

        val jarak = (10 * resources.displayMetrics.density).toInt()
        items.forEachIndexed { index, nota ->
            val itemBinding = ItemRiwayatNotaBinding.inflate(layoutInflater, container, false)
            itemBinding.tvNomorNota.text = nota.nomorNota
            itemBinding.tvTotalNota.text = formatRupiah(nota.totalBayar)
            itemBinding.tvTanggal.text = formatTanggalNota(nota.tanggalTransaksi)
            itemBinding.tvMetode.text = nota.metodePembayaran
            itemBinding.tvPelanggan.text =
                nota.namaPelanggan?.takeIf { it.isNotBlank() } ?: "Pelanggan Umum"

            if (index > 0) {
                (itemBinding.root.layoutParams as LinearLayout.LayoutParams).topMargin = jarak
            }
            container.addView(itemBinding.root)
        }
    }
}
