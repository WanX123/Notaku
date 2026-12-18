package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.UpdateTokoRequest
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityPilihJenisUsahaBinding
import kotlinx.coroutines.launch

class PilihJenisUsahaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPilihJenisUsahaBinding

    private lateinit var cards: List<LinearLayout>
    private var selected = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPilihJenisUsahaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val currentJenis = intent.getStringExtra("jenis_usaha")
        if (!currentJenis.isNullOrBlank()) {
            val idx = JENIS_USAHA.indexOfFirst { it.equals(currentJenis, ignoreCase = true) }
            if (idx >= 0) selected = idx
        }

        cards = listOf(
            binding.cardUsaha1,
            binding.cardUsaha2,
            binding.cardUsaha3,
            binding.cardUsaha4,
            binding.cardUsaha5,
            binding.cardUsaha6
        )
        cards.forEachIndexed { index, card ->
            card.setOnClickListener {
                selected = index
                updateCardSelection()
            }
        }
        updateCardSelection()

        val modeEdit = intent.getBooleanExtra("mode_edit", false)
        val modeUbahLangsung = intent.getBooleanExtra("mode_ubah_langsung", false)
        if (modeEdit || modeUbahLangsung) {
            binding.btnLanjutkan.text = "Simpan Jenis Usaha"
        }

        binding.btnLanjutkan.setOnClickListener {
            val chosen = JENIS_USAHA[selected]
            when {
                modeEdit -> {
                    val result = Intent().putExtra("jenis_usaha", chosen)
                    setResult(RESULT_OK, result)
                    finish()
                }
                modeUbahLangsung -> {
                    simpanJenisUsahaLangsung(chosen)
                }
                else -> {
                    val intent = Intent(this, ProfilTokoActivity::class.java)
                    intent.putExtra("jenis_usaha", chosen)
                    startActivity(intent)
                }
            }
        }
    }

    private fun updateCardSelection() {
        cards.forEachIndexed { i, c ->
            c.setBackgroundResource(if (i == selected) R.drawable.bg_card_selected else R.drawable.bg_card_rounded)
        }
    }

    private fun simpanJenisUsahaLangsung(jenisBaru: String) {
        val session = SessionManager(this)
        val namaToko = session.namaToko.orEmpty()
        if (session.token.isNullOrBlank() || namaToko.isBlank()) {
            finish()
            return
        }
        val btn = binding.btnLanjutkan
        btn.isEnabled = false
        btn.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.updateToko(
                    session.bearerToken(),
                    UpdateTokoRequest(
                        namaToko = namaToko,
                        jenisUsaha = jenisBaru,
                        alamat = null,
                        catatanKakiNota = null
                    )
                )
                if (res.success) {
                    session.updateProfilToko(namaToko, jenisBaru)
                    Toast.makeText(this@PilihJenisUsahaActivity, "Jenis usaha diperbarui", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@PilihJenisUsahaActivity, res.message.ifEmpty { "Gagal memperbarui jenis usaha" }, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PilihJenisUsahaActivity, e.pesanRamah(), Toast.LENGTH_LONG).show()
            } finally {
                btn.isEnabled = true
                btn.alpha = 1f
            }
        }
    }

    companion object {
        val JENIS_USAHA = listOf(
            "Warung Sembako",
            "Kedai & Kuliner",
            "Fashion",
            "Konter Pulsa",
            "Jasa & Laundry",
            "Lainnya"
        )
    }
}
