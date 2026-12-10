package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.databinding.ActivityKelolaBarangBinding

class KelolaBarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaBarangBinding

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

        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.BARANG)

        val openForm = View.OnClickListener {
            startActivity(Intent(this, TambahEditBarangActivity::class.java))
        }
        binding.btnTambahBarang.setOnClickListener(openForm)
        binding.itemBarang1.setOnClickListener(openForm)
        binding.itemBarang2.setOnClickListener(openForm)
        binding.itemBarang3.setOnClickListener(openForm)
        binding.itemBarang4.setOnClickListener(openForm)
    }
}
