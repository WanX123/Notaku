package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.BERANDA)

        binding.btnHeaderAkun.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
            finish()
        }
        binding.btnQuickBuatNota.setOnClickListener {
            startActivity(Intent(this, PilihBarangActivity::class.java))
        }
        binding.btnQuickBarang.setOnClickListener {
            startActivity(Intent(this, KelolaBarangActivity::class.java))
            finish()
        }
        binding.btnQuickRiwayat.setOnClickListener {
            startActivity(Intent(this, RiwayatNotaActivity::class.java))
            finish()
        }
        binding.btnQuickPrinter.setOnClickListener {
            startActivity(Intent(this, CetakPrinterActivity::class.java))
        }
        binding.tvLihatSemua.setOnClickListener {
            startActivity(Intent(this, RiwayatNotaActivity::class.java))
            finish()
        }

        val openDetail = View.OnClickListener {
            startActivity(Intent(this, DetailRiwayatNotaActivity::class.java))
        }
        binding.itemTransaksi1.setOnClickListener(openDetail)
        binding.itemTransaksi2.setOnClickListener(openDetail)
        binding.itemTransaksi3.setOnClickListener(openDetail)
    }
}
