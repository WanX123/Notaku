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
import com.example.notaku.data.model.Kategori
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityKelolaBarangBinding
import kotlinx.coroutines.launch

class KelolaBarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaBarangBinding
    private lateinit var session: SessionManager
    private var kategoriList: List<Kategori> = emptyList()
    private var selectedKategoriId: Int? = null
    private var hanyaStokMenipis: Boolean = false
    private var allBarang: List<Barang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKelolaBarangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        hanyaStokMenipis = intent.getBooleanExtra("filter_stok_menipis", false)
        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.BARANG)

        binding.btnTambahBarang.setOnClickListener {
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
                }
            } catch (e: Exception) {
                Toast.makeText(this@KelolaBarangActivity, e.pesanRamah(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderKategoriChips() {
        val container = binding.llKategoriContainer
        container.removeAllViews()

        container.addView(buatChip("Semua", selectedKategoriId == null && !hanyaStokMenipis) {
            selectedKategoriId = null
            hanyaStokMenipis = false
            renderKategoriChips()
            renderBarangList()
        })
        container.addView(buatChip("Stok menipis", hanyaStokMenipis) {
            hanyaStokMenipis = true
            selectedKategoriId = null
            renderKategoriChips()
            renderBarangList()
        })
        kategoriList.forEach { kat ->
            container.addView(buatChip(kat.namaKategori, selectedKategoriId == kat.idKategori) {
                selectedKategoriId = kat.idKategori
                hanyaStokMenipis = false
                renderKategoriChips()
                muatBarang()
            })
        }
    }

    private fun buatChip(teks: String, terpilih: Boolean, aksi: () -> Unit): TextView {
        val dp = resources.displayMetrics.density
        return TextView(this).apply {
            text = teks
            textSize = 12f
            setPadding((14 * dp).toInt(), (7 * dp).toInt(), (14 * dp).toInt(), (7 * dp).toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (8 * dp).toInt()
            }
            if (terpilih) {
                setBackgroundResource(R.drawable.bg_card_selected)
                setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                setTypeface(null, Typeface.BOLD)
            } else {
                setBackgroundResource(R.drawable.bg_card_rounded)
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                setTypeface(null, Typeface.NORMAL)
            }
            setOnClickListener { aksi() }
        }
    }

    private fun renderBarangList() {
        val query = binding.etSearch.text.toString().trim().lowercase()
        val filtered = allBarang.filter { b ->
            val matchKat = selectedKategoriId == null || b.idKategori == selectedKategoriId
            val matchQuery = query.isEmpty() ||
                b.namaBarang.lowercase().contains(query) ||
                b.namaKategori.lowercase().contains(query)
            val matchStok = !hanyaStokMenipis || (b.lacakStok == 1 && b.stok <= b.stokMinimum)
            matchKat && matchQuery && matchStok
        }

        val container = binding.llBarangList
        container.removeAllViews()

        if (filtered.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = when {
                query.isNotEmpty() -> "Barang \"$query\" tidak ditemukan"
                hanyaStokMenipis -> "Tidak ada barang yang stoknya menipis"
                else -> "Belum ada barang. Tekan + untuk menambah."
            }
            return
        }
        binding.tvEmpty.visibility = View.GONE

        val dp = resources.displayMetrics.density
        filtered.forEach { barang ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_card_rounded)
                setPadding((14 * dp).toInt(), (14 * dp).toInt(), (14 * dp).toInt(), (14 * dp).toInt())
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (10 * dp).toInt()
                }
                setOnClickListener {
                    val intent = Intent(this@KelolaBarangActivity, TambahEditBarangActivity::class.java).apply {
                        putExtra("id_barang", barang.idBarang)
                        putExtra("id_kategori", barang.idKategori)
                        putExtra("nama_barang", barang.namaBarang)
                        putExtra("harga_jual", barang.hargaJual)
                        putExtra("stok", barang.stok)
                        putExtra("stok_minimum", barang.stokMinimum)
                        putExtra("satuan", barang.satuan)
                        putExtra("lacak_stok", barang.lacakStok)
                    }
                    startActivity(intent)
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
            val stokMenipis = barang.lacakStok == 1 && barang.stok <= barang.stokMinimum
            val tvSub = TextView(this).apply {
                text = "${barang.namaKategori} • Stok: ${barang.stok} ${barang.satuan}" +
                    if (stokMenipis) " • Stok menipis" else ""
                textSize = 12f
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (stokMenipis) R.color.danger_red else R.color.text_secondary
                    )
                )
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (2 * dp).toInt() }
            }
            infoCol.addView(tvNama)
            infoCol.addView(tvSub)

            val tvHarga = TextView(this).apply {
                text = formatRupiah(barang.hargaJual)
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.primary_dark))
                setTypeface(null, Typeface.BOLD)
            }

            card.addView(infoCol)
            card.addView(tvHarga)
            container.addView(card)
        }
    }

    private fun tutupKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
    }
}
