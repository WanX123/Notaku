package com.example.notaku

import android.graphics.Typeface
import android.os.Bundle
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
import com.example.notaku.data.model.UpdatePengaturanRequest
import com.example.notaku.databinding.ActivityCetakPrinterBinding
import kotlinx.coroutines.launch

class CetakPrinterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCetakPrinterBinding
    private lateinit var session: SessionManager
    private val printerNames = listOf("RPP02N Thermal", "Epson TM-T82X", "Xprinter XP-58IIH")
    private lateinit var printerViews: List<TextView>
    private var selectedPrinter = "RPP02N Thermal"
    private var selectedKertas = "58mm"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCetakPrinterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        printerViews = listOf(binding.tvPrinter1, binding.tvPrinter2, binding.tvPrinter3)

        printerViews.forEachIndexed { index, tv ->
            tv.setOnClickListener {
                selectedPrinter = printerNames[index]
                renderPrinterSelection()
            }
        }

        binding.btnKertas58.setOnClickListener {
            selectedKertas = "58mm"
            renderKertasSelection()
        }
        binding.btnKertas80.setOnClickListener {
            selectedKertas = "80mm"
            renderKertasSelection()
        }

        renderPrinterSelection()
        renderKertasSelection()
        muatPengaturan()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnCetakSekarang.setOnClickListener {
            simpanDanCetak()
        }
    }

    private fun muatPengaturan() {
        if (session.token.isNullOrBlank()) return
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getPengaturan(session.bearerToken())
                val data = res.data
                if (res.success && data != null) {
                    if (!data.namaPrinterTerakhir.isNullOrBlank() && data.namaPrinterTerakhir in printerNames) {
                        selectedPrinter = data.namaPrinterTerakhir
                    }
                    if (data.ukuranKertas == "80mm" || data.ukuranKertas == "58mm") {
                        selectedKertas = data.ukuranKertas
                    }
                    binding.switchCetakLogo.isChecked = data.cetakLogo == 1
                    renderPrinterSelection()
                    renderKertasSelection()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun renderPrinterSelection() {
        binding.tvPrinterAktif.text = selectedPrinter
        printerViews.forEachIndexed { index, tv ->
            val name = printerNames[index]
            if (name == selectedPrinter) {
                tv.text = "$name (Aktif)"
                tv.setTextColor(ContextCompat.getColor(this, R.color.primary_dark))
                tv.setTypeface(null, Typeface.BOLD)
            } else {
                tv.text = name
                tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
                tv.setTypeface(null, Typeface.NORMAL)
            }
        }
    }

    private fun renderKertasSelection() {
        val is58 = selectedKertas == "58mm"
        applyKertasStyle(binding.btnKertas58, is58)
        applyKertasStyle(binding.btnKertas80, !is58)
    }

    private fun applyKertasStyle(view: TextView, selected: Boolean) {
        if (selected) {
            view.setBackgroundResource(R.drawable.bg_card_selected)
            view.setTextColor(ContextCompat.getColor(this, R.color.primary_dark))
            view.setTypeface(null, Typeface.BOLD)
        } else {
            view.setBackgroundResource(R.drawable.bg_card_rounded)
            view.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            view.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun simpanDanCetak() {
        val cetakLogo = if (binding.switchCetakLogo.isChecked) 1 else 0
        session.simpanPrinter(selectedPrinter, selectedKertas)
        lifecycleScope.launch {
            try {
                if (!session.token.isNullOrBlank()) {
                    RetrofitClient.api.updatePengaturan(
                        session.bearerToken(),
                        UpdatePengaturanRequest(
                            cetakLogo = cetakLogo,
                            namaPrinterTerakhir = selectedPrinter,
                            ukuranKertas = selectedKertas
                        )
                    )
                }
            } catch (_: Exception) {
            }
            val labelKertas = if (selectedKertas == "80mm") "80 mm" else "58 mm"
            Toast.makeText(
                this@CetakPrinterActivity,
                "Mencetak struk ke $selectedPrinter ($labelKertas)...",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }
}
