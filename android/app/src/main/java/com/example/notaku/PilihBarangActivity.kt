package com.example.notaku

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.databinding.ActivityPilihBarangBinding

class PilihBarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPilihBarangBinding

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

        binding.btnBack.setOnClickListener { finish() }
        binding.btnTambahBarangBaru.setOnClickListener {
            startActivity(Intent(this, TambahEditBarangActivity::class.java))
        }
        binding.btnLanjutDetailNota.setOnClickListener {
            startActivity(Intent(this, DetailNotaActivity::class.java))
        }
    }
}
