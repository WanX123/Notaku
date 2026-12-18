package com.example.notaku

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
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
import com.example.notaku.data.model.Barang
import com.example.notaku.data.model.CartItem
import com.example.notaku.data.model.Kategori
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityPilihBarangBinding
import com.google.gson.Gson
import kotlinx.coroutines.launch

class PilihBarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPilihBarangBinding
    private lateinit var session: SessionManager
    private var kategoriList: List<Kategori> = emptyList()
    private var selectedKategoriId: Int? = null
    private var allBarang: List<Barang> = emptyList()
    private val cartQty = mutableMapOf<Int, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPilihBarangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        binding.btnBack.setOnClickListener { finish() }
        binding.btnTambahBarangBaru.setOnClickListener {
            startActivity(Intent(this, TambahEditBarangActivity::class.java))
        }

        binding.btnSearch.setOnClickListener {
            tutupKeyboard()
            muatBarang()
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                tutupKeyboard()
                muatBarang()
                true
            } else {
                false
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                renderBarangList()
            }
        })

        binding.btnLanjutDetailNota.setOnClickListener {
            val selectedItems = allBarang.filter { (cartQty[it.idBarang] ?: 0) > 0 }
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Pilih minimal 1 barang terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val cart = selectedItems.map {
                CartItem(
                    idBarang = it.idBarang,
                    namaBarang = it.namaBarang,
                    hargaJual = it.hargaJual,
                    qty = cartQty[it.idBarang] ?: 0,
                    satuan = it.satuan
                )
            }
            val intent = Intent(this, DetailNotaActivity::class.java).apply {
                putExtra("items_json", Gson().toJson(cart))
            }
            startActivity(intent)
        }

        updateCartSummary()
    }

    override fun onResume() {
        super.onResume()
        muatKategori()
        muatBarang()
    }

    private fun muatKategori() {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getKategori(session.bearerToken())
                if (res.success && res.data != null) {
                    kategoriList = res.data
                    renderKategoriChips()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun muatBarang() {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getBarang(
                    auth = session.bearerToken(),
                    idKategori = selectedKategoriId,
                    q = binding.etSearch.text.toString().trim().ifEmpty { null }
                )
                if (res.success && res.data != null) {
                    allBarang = res.data
                    renderBarangList()
                    updateCartSummary()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PilihBarangActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderKategoriChips() {
        val container = binding.llKategoriContainer
        container.removeAllViews()
        val dp = resources.displayMetrics.density

        val items = listOf(Kategori(0, "Semua")) + kategoriList
        items.forEachIndexed { index, kat ->
            val katId = if (kat.idKategori == 0) null else kat.idKategori
            val isSelected = selectedKategoriId == katId
            val tv = TextView(this).apply {
                text = kat.namaKategori
                textSize = 12f
                setPadding((14 * dp).toInt(), (7 * dp).toInt(), (14 * dp).toInt(), (7 * dp).toInt())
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
                    selectedKategoriId = katId
                    renderKategoriChips()
                    muatBarang()
                }
            }
            container.addView(tv)
        }
    }

    private fun renderBarangList() {
        val query = binding.etSearch.text.toString().trim().lowercase()
        val filtered = allBarang.filter { b ->
            val matchKat = selectedKategoriId == null || b.idKategori == selectedKategoriId
            val matchQuery = query.isEmpty() ||
                b.namaBarang.lowercase().contains(query) ||
                b.namaKategori.lowercase().contains(query)
            matchKat && matchQuery
        }

        val container = binding.llBarangList
        container.removeAllViews()

        if (filtered.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = if (query.isNotEmpty()) {
                "Barang \"$query\" tidak ditemukan"
            } else {
                "Belum ada barang. Tekan + di kanan atas untuk menambah."
            }
            return
        }
        binding.tvEmpty.visibility = View.GONE

        val dp = resources.displayMetrics.density
        filtered.forEach { barang ->
            val qty = cartQty[barang.idBarang] ?: 0
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(if (qty > 0) R.drawable.bg_card_selected else R.drawable.bg_card_rounded)
                setPadding((14 * dp).toInt(), (14 * dp).toInt(), (14 * dp).toInt(), (14 * dp).toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (10 * dp).toInt()
                }
            }

            val infoCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvNama = TextView(this).apply {
                text = barang.namaBarang
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setTypeface(null, Typeface.BOLD)
            }
            val tvSub = TextView(this).apply {
                text = "${formatRupiah(barang.hargaJual)} • Stok: ${barang.stok} ${barang.satuan}"
                textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (2 * dp).toInt() }
            }
            infoCol.addView(tvNama)
            infoCol.addView(tvSub)
            card.addView(infoCol)

            if (qty == 0) {
                val btnPlus = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams((32 * dp).toInt(), (32 * dp).toInt())
                    setBackgroundResource(R.drawable.bg_circle_fab)
                    setPadding((6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt())
                    setImageResource(R.drawable.ic_add)
                    setColorFilter(ContextCompat.getColor(context, R.color.white))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        ubahQty(barang, 1)
                    }
                }
                card.addView(btnPlus)
            } else {
                val stepper = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setBackgroundResource(R.drawable.bg_badge_pill)
                    setPadding((8 * dp).toInt(), (4 * dp).toInt(), (8 * dp).toInt(), (4 * dp).toInt())
                }
                val btnMin = TextView(this).apply {
                    text = "−"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                    setPadding((8 * dp).toInt(), (2 * dp).toInt(), (8 * dp).toInt(), (2 * dp).toInt())
                    setOnClickListener { ubahQty(barang, -1) }
                }
                val tvQty = TextView(this).apply {
                    text = qty.toString()
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                    setPadding((6 * dp).toInt(), 0, (6 * dp).toInt(), 0)
                }
                val btnAdd = TextView(this).apply {
                    text = "+"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                    setPadding((8 * dp).toInt(), (2 * dp).toInt(), (8 * dp).toInt(), (2 * dp).toInt())
                    setOnClickListener { ubahQty(barang, 1) }
                }
                stepper.addView(btnMin)
                stepper.addView(tvQty)
                stepper.addView(btnAdd)
                card.addView(stepper)
            }

            container.addView(card)
        }
    }

    private fun ubahQty(barang: Barang, delta: Int) {
        val current = cartQty[barang.idBarang] ?: 0
        val next = current + delta
        if (next <= 0) {
            cartQty.remove(barang.idBarang)
        } else {
            if (barang.lacakStok == 1 && next > barang.stok) {
                Toast.makeText(this, "Stok ${barang.namaBarang} tersisa ${barang.stok}", Toast.LENGTH_SHORT).show()
                return
            }
            cartQty[barang.idBarang] = next
        }
        renderBarangList()
        updateCartSummary()
    }

    private fun updateCartSummary() {
        var totalQty = 0
        var totalHarga = 0
        allBarang.forEach { b ->
            val q = cartQty[b.idBarang] ?: 0
            if (q > 0) {
                totalQty += q
                totalHarga += b.hargaJual * q
            }
        }
        binding.tvCartCount.text = "$totalQty barang dipilih"
        binding.tvCartTotal.text = formatRupiah(totalHarga)
    }

    private fun tutupKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
    }
}
