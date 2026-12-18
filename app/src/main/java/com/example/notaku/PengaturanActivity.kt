package com.example.notaku

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.UpdatePengaturanRequest
import com.example.notaku.databinding.ActivityPengaturanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding
    private var memuatPengaturan = false

    private val prefsIzin by lazy { getSharedPreferences("notaku_izin", MODE_PRIVATE) }

    private val mintaIzinNotif = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diberikan ->
        if (diberikan) {
            aktifkanNotifStok()
        } else {
            ubahSwitchNotif(false)
            if (!shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                tampilkanDialogIzinNotifDiblokir()
            } else {
                tampilkanIzinNotifDitolak()
            }
        }
    }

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
        tampilkanInfoToko()

        binding.cardEditProfilToko.setOnClickListener {
            val intent = Intent(this, ProfilTokoActivity::class.java)
            intent.putExtra("mode_edit", true)
            startActivity(intent)
        }
        binding.menuPrinterThermal.setOnClickListener {
            startActivity(Intent(this, CetakPrinterActivity::class.java))
        }
        binding.menuUbahJenisUsaha.setOnClickListener {
            val intent = Intent(this, PilihJenisUsahaActivity::class.java)
            intent.putExtra("mode_ubah_langsung", true)
            intent.putExtra("jenis_usaha", SessionManager(this).jenisUsaha.orEmpty())
            startActivity(intent)
        }
        binding.switchNotifStok.setOnCheckedChangeListener { _, checked ->
            if (memuatPengaturan) return@setOnCheckedChangeListener
            if (checked) mintaIzinNotifikasi() else simpanNotifStok(aktif = false)
        }
        binding.menuJamNotifStok.setOnClickListener { pilihJamNotif() }
        binding.menuKeluarSplash.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari Akun?")
                .setMessage("Anda yakin ingin keluar? Sesi Anda akan berakhir.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar") { _, _ ->
                    NotifikasiStokScheduler.batalkan(this)
                    SessionManager(this).bersihkan()
                    startActivity(Intent(this, SplashActivity::class.java))
                    finishAffinity()
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanInfoToko()
    }

    private fun tampilkanInfoToko() {
        val session = SessionManager(this)
        if (!session.namaToko.isNullOrBlank()) {
            binding.tvNamaToko.text = session.namaToko
        }
        if (!session.jenisUsaha.isNullOrBlank()) {
            binding.tvJenisUsaha.text = "${session.jenisUsaha} • Edit Profil"
        }
        binding.tvPrinterInfo.text = "${session.namaPrinter} • ${session.ukuranKertas}"
        binding.tvJamNotifStok.text = rapikanJam(session.jamNotifStok)

        if (!session.token.isNullOrBlank()) {
            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.api.getPengaturan(session.bearerToken())
                    val p = res.data
                    if (res.success && p != null) {
                        val printer = p.namaPrinterTerakhir?.takeIf { it.isNotBlank() } ?: session.namaPrinter
                        val kertas = p.ukuranKertas?.takeIf { it.isNotBlank() } ?: session.ukuranKertas
                        session.simpanPrinter(printer, kertas)
                        binding.tvPrinterInfo.text = "$printer • $kertas"

                        val jam = rapikanJam(p.jamNotifStok)
                        val aktif = p.notifStok == 1 && punyaIzinNotif()
                        ubahSwitchNotif(aktif)
                        binding.tvJamNotifStok.text = jam
                        session.simpanNotifStok(aktif, jam)
                        NotifikasiStokScheduler.sync(this@PengaturanActivity, session)
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || punyaIzinNotif()) {
            aktifkanNotifStok()
            return
        }
        val izin = Manifest.permission.POST_NOTIFICATIONS
        when {
            !pernahMintaIzinNotif() || shouldShowRequestPermissionRationale(izin) ->
                tampilkanAlasanNotif {
                    tandaiPernahMintaIzinNotif()
                    mintaIzinNotif.launch(izin)
                }

            else -> {
                ubahSwitchNotif(false)
                tampilkanDialogIzinNotifDiblokir()
            }
        }
    }

    private fun tampilkanAlasanNotif(onLanjut: () -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Izin Notifikasi")
            .setMessage("Izin notifikasi diperlukan agar Anda mendapat peringatan saat stok barang menipis.")
            .setPositiveButton("Lanjutkan") { _, _ -> onLanjut() }
            .setNegativeButton("Batal") { _, _ -> ubahSwitchNotif(false) }
            .show()
    }

    private fun tampilkanIzinNotifDitolak() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Izin Notifikasi Ditolak")
            .setMessage("Notifikasi tidak akan muncul. Anda tetap dapat melihat penanda stok menipis di Kelola Barang.")
            .setPositiveButton("Coba Lagi") { _, _ -> mintaIzinNotif.launch(Manifest.permission.POST_NOTIFICATIONS) }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun tampilkanDialogIzinNotifDiblokir() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Izin Notifikasi Diblokir")
            .setMessage("Izin notifikasi dinonaktifkan. Aktifkan melalui Pengaturan aplikasi agar peringatan stok bisa muncul.")
            .setPositiveButton("Buka Pengaturan") { _, _ ->
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")
                    )
                )
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun aktifkanNotifStok() {
        simpanNotifStok(aktif = true)
    }

    private fun simpanNotifStok(aktif: Boolean) {
        val session = SessionManager(this)
        val jam = rapikanJam(session.jamNotifStok)
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.updatePengaturan(
                    session.bearerToken(),
                    UpdatePengaturanRequest(
                        notifStok = if (aktif) 1 else 0,
                        jamNotifStok = jam
                    )
                )
                if (res.success) {
                    session.simpanNotifStok(aktif, jam)
                    ubahSwitchNotif(aktif)
                    if (aktif) {
                        NotifikasiStokScheduler.sync(this@PengaturanActivity, session)
                    } else {
                        NotifikasiStokScheduler.batalkan(this@PengaturanActivity)
                    }
                } else {
                    ubahSwitchNotif(!aktif)
                    Toast.makeText(this@PengaturanActivity, res.message.ifBlank { "Gagal menyimpan pengaturan" }, Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                ubahSwitchNotif(!aktif)
                Toast.makeText(this@PengaturanActivity, "Gagal menyimpan pengaturan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pilihJamNotif() {
        val session = SessionManager(this)
        val (jam, menit) = jamSekarang(session.jamNotifStok)
        TimePickerDialog(this, { _, h, m ->
            val baru = String.format("%02d:%02d", h, m)
            binding.tvJamNotifStok.text = baru
            session.simpanJamNotifStok("$baru:00")
            simpanJamKeServer(baru)
        }, jam, menit, true).show()
    }

    private fun simpanJamKeServer(jam: String) {
        val session = SessionManager(this)
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.updatePengaturan(
                    session.bearerToken(),
                    UpdatePengaturanRequest(jamNotifStok = jam)
                )
                if (res.success) {
                    session.simpanJamNotifStok("$jam:00")
                    if (binding.switchNotifStok.isChecked) {
                        NotifikasiStokScheduler.jadwalkanUlang(this@PengaturanActivity, session)
                    }
                } else {
                    Toast.makeText(this@PengaturanActivity, res.message.ifBlank { "Gagal menyimpan jam" }, Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(this@PengaturanActivity, "Gagal menyimpan jam", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun ubahSwitchNotif(nilai: Boolean) {
        memuatPengaturan = true
        binding.switchNotifStok.isChecked = nilai
        memuatPengaturan = false
    }

    private fun punyaIzinNotif(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun pernahMintaIzinNotif(): Boolean =
        prefsIzin.getBoolean(KEY_PERNAH_MINTA_NOTIF, false)

    private fun tandaiPernahMintaIzinNotif() {
        prefsIzin.edit().putBoolean(KEY_PERNAH_MINTA_NOTIF, true).apply()
    }

    private fun rapikanJam(jam: String?): String =
        jam?.trim()?.take(5)?.takeIf { it.length == 5 } ?: "08:00"

    private fun jamSekarang(jam: String): Pair<Int, Int> {
        val bagian = rapikanJam(jam).split(":")
        val h = bagian.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val m = bagian.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return h to m
    }

    companion object {
        private const val KEY_PERNAH_MINTA_NOTIF = "pernah_minta_notif"
    }
}
