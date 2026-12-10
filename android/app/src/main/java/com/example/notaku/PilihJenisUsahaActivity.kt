package com.example.notaku

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notaku.databinding.ActivityPilihJenisUsahaBinding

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
                cards.forEachIndexed { i, c ->
                    c.setBackgroundResource(if (i == index) R.drawable.bg_card_selected else R.drawable.bg_card_rounded)
                }
            }
        }
        cards[selected].setBackgroundResource(R.drawable.bg_card_selected)

        binding.btnLanjutkan.setOnClickListener {
            val intent = Intent(this, ProfilTokoActivity::class.java)
            intent.putExtra("jenis_usaha", JENIS_USAHA[selected])
            startActivity(intent)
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
