package com.example.notaku

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.data.model.CartItem
import com.example.notaku.databinding.ActivityDetailNotaBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DetailNotaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailNotaBinding
    private var items: List<CartItem> = emptyList()
    private var subtotal = 0
    private var diskon = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailNotaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        items = bacaItems()
        if (items.isEmpty()) {
            Toast.makeText(this, "Belum ada barang yang dipilih", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        renderDaftarBarang()
        hitungRingkasan()

        binding.etDiskon.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                hitungRingkasan()
            }
        })

        binding.btnBack.setOnClickListener { finish() }
        binding.tvTambahItem.setOnClickListener { finish() }
        binding.btnLanjutPembayaran.setOnClickListener {
            hitungRingkasan()
            val intent = Intent(this, PembayaranActivity::class.java).apply {
                putExtra("items_json", Gson().toJson(items))
                putExtra("nama_pelanggan", binding.etNamaPelanggan.text.toString().trim())
                putExtra("diskon", diskon)
            }
            startActivity(intent)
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

    private fun renderDaftarBarang() {
        val container = binding.llDaftarBarang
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
                    ).apply { topMargin = (12 * dp).toInt() }
                }
            }

            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvNama = TextView(this).apply {
                text = item.namaBarang
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setTypeface(null, Typeface.BOLD)
            }
            val tvQty = TextView(this).apply {
                text = "${item.qty} x ${formatRupiah(item.hargaJual)}"
                textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            }
            info.addView(tvNama)
            info.addView(tvQty)

            val tvSubtotal = TextView(this).apply {
                text = formatRupiah(item.hargaJual * item.qty)
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setTypeface(null, Typeface.BOLD)
            }

            row.addView(info)
            row.addView(tvSubtotal)
            container.addView(row)
        }
    }

    private fun hitungRingkasan() {
        subtotal = items.sumOf { it.hargaJual * it.qty }
        val diskonInput = binding.etDiskon.text.toString().toIntOrNull() ?: 0
        diskon = diskonInput.coerceIn(0, subtotal)
        val totalQty = items.sumOf { it.qty }
        val total = subtotal - diskon

        binding.tvSubtotalLabel.text = "Subtotal ($totalQty item)"
        binding.tvSubtotal.text = formatRupiah(subtotal)
        binding.tvDiskonNominal.text = "- ${formatRupiah(diskon)}"
        binding.tvTotal.text = formatRupiah(total)
    }
}
