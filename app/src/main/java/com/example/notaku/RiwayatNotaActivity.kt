package com.example.notaku

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.Nota
import com.example.notaku.data.model.NotaListData
import com.example.notaku.data.model.NotaRingkasan
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityRiwayatNotaBinding
import com.example.notaku.databinding.ItemRiwayatNotaBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RiwayatNotaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatNotaBinding
    private lateinit var session: SessionManager
    private var muatJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRiwayatNotaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.RIWAYAT)

        binding.etCariRiwayat.doAfterTextChanged { text ->
            jadwalkanPencarian(text?.toString().orEmpty().trim())
        }

        muatJob = lifecycleScope.launch { muatRiwayat("") }
    }

    private fun jadwalkanPencarian(query: String) {
        muatJob?.cancel()
        muatJob = lifecycleScope.launch {
            delay(350)
            muatRiwayat(query)
        }
    }

    private suspend fun muatRiwayat(query: String) {
        try {
            val res = RetrofitClient.api.getNotaList(
                session.bearerToken(),
                q = query.ifBlank { null }
            )
            if (!res.success) {
                Toast.makeText(
                    this,
                    res.message.ifBlank { "Gagal memuat riwayat nota" },
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            val data = res.data ?: NotaListData()
            renderRingkasan(data.ringkasan)
            renderDaftar(data.items, query.isNotBlank())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Toast.makeText(this, e.pesanRamah(), Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderRingkasan(ringkasan: NotaRingkasan) {
        binding.tvTotalTransaksi.text = "${ringkasan.totalNota} Nota"
        binding.tvTotalPemasukan.text = formatRupiah(ringkasan.totalOmzet)
    }

    private fun renderDaftar(items: List<Nota>, sedangMencari: Boolean) {
        val container = binding.llRiwayatList
        container.removeAllViews()

        if (items.isEmpty()) {
            container.visibility = View.GONE
            binding.tvEmptyRiwayat.visibility = View.VISIBLE
            binding.tvEmptyRiwayat.text = if (sedangMencari) {
                "Nota tidak ditemukan"
            } else {
                "Belum ada riwayat nota"
            }
            return
        }

        binding.tvEmptyRiwayat.visibility = View.GONE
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
