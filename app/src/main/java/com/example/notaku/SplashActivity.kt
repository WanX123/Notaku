package com.example.notaku

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.databinding.ActivitySplashBinding
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnMulaiSekarang.setOnClickListener {
            startActivity(Intent(this, PilihJenisUsahaActivity::class.java))
        }

        binding.tvSudahPunyaToko.setOnClickListener {
            startActivity(Intent(this, MasukActivity::class.java))
        }

        validasiSesi()
    }

    private fun validasiSesi() {
        val session = SessionManager(this)
        if (session.token.isNullOrBlank()) return

        lifecycleScope.launch {
            val sesiValid = try {
                val res = RetrofitClient.api.getToko(session.bearerToken())
                res.success && res.data != null
            } catch (_: Exception) {
                false
            }

            if (sesiValid) {
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                finish()
            } else {
                session.bersihkan()
            }
        }
    }
}
