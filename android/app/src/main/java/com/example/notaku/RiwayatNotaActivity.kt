package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.databinding.ActivityRiwayatNotaBinding

class RiwayatNotaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatNotaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRiwayatNotaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.RIWAYAT)

        val openDetail = View.OnClickListener {
            startActivity(Intent(this, DetailRiwayatNotaActivity::class.java))
        }
        binding.itemRiwayat1.setOnClickListener(openDetail)
        binding.itemRiwayat2.setOnClickListener(openDetail)
        binding.itemRiwayat3.setOnClickListener(openDetail)
    }
}
