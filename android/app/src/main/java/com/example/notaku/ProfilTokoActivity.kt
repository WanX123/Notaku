package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.AuthRepository
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.RegisterRequest
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityProfilTokoBinding
import kotlinx.coroutines.launch

class ProfilTokoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfilTokoBinding
    private val repo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfilTokoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener { finish() }

        // Chip jenis usaha yang dibawa dari Screen 02
        val jenisUsaha = intent.getStringExtra("jenis_usaha") ?: ""
        binding.tvChipJenisUsaha.text = jenisUsaha.ifEmpty { "Pilih jenis usaha" }
        binding.chipJenisUsaha.setOnClickListener { finish() }

        binding.btnSimpanMasuk.setOnClickListener {
            val nama = binding.etNamaToko.text.toString().trim()
            val jenis = jenisUsaha
            val no = binding.etNoHp.text.toString()
            val digitsOnly = no.filter { it.isDigit() }
            val pin = binding.etPin.text.toString().trim()
            val pinKonfirmasi = binding.etKonfirmasiPin.text.toString().trim()
            val alamat = binding.etAlamatToko.text.toString().trim()
            val catatan = binding.etCatatanStruk.text.toString().trim()

            when {
                nama.isEmpty() -> toast("Nama toko wajib diisi")
                jenis.isEmpty() -> toast("Jenis usaha belum dipilih")
                digitsOnly.length < 10 || digitsOnly.length > 15 ->
                    toast("Nomor harus 10-15 digit")
                pin.length < 4 || pin.length > 6 ->
                    toast("PIN harus 4 sampai 6 digit")
                pin != pinKonfirmasi ->
                    toast("PIN dan Konfirmasi PIN tidak sama")
                else -> daftar(nama, jenis, digitsOnly, pin, alamat, catatan)
            }
        }
    }

    private fun daftar(
        nama: String,
        jenis: String,
        no: String,
        pin: String,
        alamat: String,
        catatan: String
    ) {
        val btn = binding.btnSimpanMasuk
        btn.isEnabled = false
        btn.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val response = repo.register(
                    RegisterRequest(
                        namaToko = nama,
                        jenisUsaha = jenis,
                        no = no,
                        pin = pin,
                        alamat = alamat.ifEmpty { null },
                        catatanKakiNota = catatan.ifEmpty { null }
                    )
                )
                if (response.success && response.data != null) {
                    SessionManager(this@ProfilTokoActivity).simpanSesi(response.data)
                    toast(response.message.ifEmpty { "Toko berhasil didaftarkan" })
                    startActivity(Intent(this@ProfilTokoActivity, SuksesRegistrasiActivity::class.java))
                    finish()
                } else {
                    toast(response.message.ifEmpty { "Gagal mendaftarkan toko" })
                }
            } catch (e: Exception) {
                toast(e.pesanRamah())
            } finally {
                btn.isEnabled = true
                btn.alpha = 1f
            }
        }
    }

    private fun toast(pesan: String) {
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
    }
}
