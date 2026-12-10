package com.example.notaku

import android.app.Activity
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.notaku.databinding.LayoutBottomNavBinding

object BottomNavHelper {

    enum class Tab { BERANDA, BARANG, RIWAYAT, AKUN }

    fun setup(activity: Activity, nav: LayoutBottomNavBinding, activeTab: Tab) {
        val activeColor = ContextCompat.getColor(activity, R.color.primary)
        val inactiveColor = ContextCompat.getColor(activity, R.color.text_secondary)

        nav.ivNavBeranda.setColorFilter(if (activeTab == Tab.BERANDA) activeColor else inactiveColor)
        nav.tvNavBeranda.setTextColor(if (activeTab == Tab.BERANDA) activeColor else inactiveColor)

        nav.ivNavBarang.setColorFilter(if (activeTab == Tab.BARANG) activeColor else inactiveColor)
        nav.tvNavBarang.setTextColor(if (activeTab == Tab.BARANG) activeColor else inactiveColor)

        nav.ivNavRiwayat.setColorFilter(if (activeTab == Tab.RIWAYAT) activeColor else inactiveColor)
        nav.tvNavRiwayat.setTextColor(if (activeTab == Tab.RIWAYAT) activeColor else inactiveColor)

        nav.ivNavAkun.setColorFilter(if (activeTab == Tab.AKUN) activeColor else inactiveColor)
        nav.tvNavAkun.setTextColor(if (activeTab == Tab.AKUN) activeColor else inactiveColor)

        nav.navBeranda.setOnClickListener {
            if (activeTab != Tab.BERANDA) {
                activity.startActivity(Intent(activity, MainActivity::class.java))
                activity.finish()
            }
        }
        nav.navBarang.setOnClickListener {
            if (activeTab != Tab.BARANG) {
                activity.startActivity(Intent(activity, KelolaBarangActivity::class.java))
                activity.finish()
            }
        }
        nav.btnNavTambahNota.setOnClickListener {
            activity.startActivity(Intent(activity, PilihBarangActivity::class.java))
        }
        nav.navRiwayat.setOnClickListener {
            if (activeTab != Tab.RIWAYAT) {
                activity.startActivity(Intent(activity, RiwayatNotaActivity::class.java))
                activity.finish()
            }
        }
        nav.navAkun.setOnClickListener {
            if (activeTab != Tab.AKUN) {
                activity.startActivity(Intent(activity, PengaturanActivity::class.java))
                activity.finish()
            }
        }
    }
}
