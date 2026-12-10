package com.example.notaku

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.databinding.ActivityPengaturanBinding

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.AKUN)

        binding.cardEditProfilToko.setOnClickListener {
            startActivity(Intent(this, ProfilTokoActivity::class.java))
        }
        binding.menuPrinterThermal.setOnClickListener {
            startActivity(Intent(this, CetakPrinterActivity::class.java))
        }
        binding.menuUbahJenisUsaha.setOnClickListener {
            startActivity(Intent(this, PilihJenisUsahaActivity::class.java))
        }
        binding.menuKeluarSplash.setOnClickListener {
            startActivity(Intent(this, SplashActivity::class.java))
            finishAffinity()
        }
    }
}
