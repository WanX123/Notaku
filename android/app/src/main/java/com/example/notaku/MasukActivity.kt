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
import com.example.notaku.data.model.LoginRequest
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityMasukBinding
import kotlinx.coroutines.launch

class MasukActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMasukBinding
    private val repo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMasukBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnMasuk.setOnClickListener {
            val no = binding.etNoHp.text.toString()
            val digitsOnly = no.filter { it.isDigit() }
            val pin = binding.etPin.text.toString().trim()

            when {
                digitsOnly.length < 10 || digitsOnly.length > 15 ->
                    toast("Nomor harus 10-15 digit")
                pin.isEmpty() ->
                    toast("PIN wajib diisi")
                else -> masuk(digitsOnly, pin)
            }
        }
    }

    private fun masuk(no: String, pin: String) {
        val btn = binding.btnMasuk
        btn.isEnabled = false
        btn.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val response = repo.login(LoginRequest(no = no, pin = pin))
                if (response.success && response.data != null) {
                    SessionManager(this@MasukActivity).simpanSesi(response.data)
                    toast(response.message.ifEmpty { "Login berhasil" })
                    startActivity(Intent(this@MasukActivity, MainActivity::class.java))
                    finishAffinity()
                } else {
                    toast(response.message.ifEmpty { "Nomor atau PIN salah" })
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
