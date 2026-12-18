package com.example.notaku

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.notaku.data.AuthRepository
import com.example.notaku.data.RetrofitClient
import com.example.notaku.data.SessionManager
import com.example.notaku.data.model.RegisterRequest
import com.example.notaku.data.model.UpdateTokoRequest
import com.example.notaku.data.pesanRamah
import com.example.notaku.databinding.ActivityProfilTokoBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max

class ProfilTokoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfilTokoBinding
    private val repo = AuthRepository()
    private lateinit var session: SessionManager
    private var jenisUsaha: String = ""
    private var isEditMode: Boolean = false
    private var pendingUploadType: String = "logo"
    private var pendingLogo: GambarSiap? = null
    private var pendingQris: GambarSiap? = null
    private var cameraUri: Uri? = null

    private val prefsIzin by lazy { getSharedPreferences("notaku_izin", MODE_PRIVATE) }

    private data class GambarSiap(
        val bytes: ByteArray,
        val mime: String,
        val ekstensi: String
    )

    private val pilihJenisLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val baru = result.data?.getStringExtra("jenis_usaha").orEmpty()
            if (baru.isNotEmpty()) {
                jenisUsaha = baru
                binding.tvChipJenisUsaha.text = jenisUsaha
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            prosesGambar(pendingUploadType, uri)
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { berhasil ->
        val uri = cameraUri
        if (berhasil && uri != null) {
            prosesGambar(pendingUploadType, uri)
        } else {
            toast("Pengambilan foto dibatalkan")
        }
    }

    private val mintaIzinKameraLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diberikan ->
        if (diberikan) {
            bukaKamera()
        } else {
            tanganiIzinKameraDitolak()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfilTokoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        session = SessionManager(this)
        binding.btnBack.setOnClickListener { finish() }

        binding.cardLogo.setOnClickListener { pilihSumberGambar("logo") }
        binding.cardQris.setOnClickListener { pilihSumberGambar("qris") }

        isEditMode = intent.getBooleanExtra("mode_edit", false) ||
            (!session.token.isNullOrBlank() && intent.getStringExtra("jenis_usaha") == null)

        if (isEditMode) {
            setupEditMode()
        } else {
            jenisUsaha = intent.getStringExtra("jenis_usaha") ?: ""
            binding.tvChipJenisUsaha.text = jenisUsaha.ifEmpty { "Pilih jenis usaha" }
            binding.chipJenisUsaha.setOnClickListener { finish() }
        }

        binding.btnSimpanMasuk.setOnClickListener {
            val nama = binding.etNamaToko.text.toString().trim()
            val jenis = jenisUsaha
            val no = binding.etNoHp.text.toString()
            val digitsOnly = no.filter { it.isDigit() }
            val pin = binding.etPin.text.toString().trim()
            val pinKonfirmasi = binding.etKonfirmasiPin.text.toString().trim()
            val alamat = binding.etAlamatToko.text.toString().trim()
            val catatan = binding.etCatatanStruk.text.toString().trim()

            if (isEditMode) {
                when {
                    nama.isEmpty() -> toast("Nama toko wajib diisi")
                    jenis.isEmpty() -> toast("Jenis usaha belum dipilih")
                    (pin.isNotEmpty() || pinKonfirmasi.isNotEmpty()) && (pin.length < 4 || pin.length > 6) ->
                        toast("PIN baru harus 4 sampai 6 digit")
                    (pin.isNotEmpty() || pinKonfirmasi.isNotEmpty()) && pin != pinKonfirmasi ->
                        toast("PIN baru dan Konfirmasi PIN baru tidak sama")
                    else -> simpanPerubahan(nama, jenis, alamat, catatan, pin.ifEmpty { null })
                }
            } else {
                when {
                    nama.isEmpty() -> toast("Nama toko wajib diisi")
                    jenis.isEmpty() -> toast("Jenis usaha belum dipilih")
                    digitsOnly.length < 10 || digitsOnly.length > 15 ->
                        toast("Nomor harus 10-15 digit")
                    pin.length < 4 || pin.length > 6 ->
                        toast("PIN harus 4 sampai 6 digit")
                    pin != pinKonfirmasi ->
                        toast("PIN dan Konfirmasi PIN tidak sama")
                    else -> daftar(nama, jenis, digitsOnly, pin, alamat, catatan)
                }
            }
        }
    }

    private fun pilihSumberGambar(type: String) {
        pendingUploadType = type
        val judul = if (type == "logo") "Ganti Logo Toko" else "Ganti Gambar QRIS"
        MaterialAlertDialogBuilder(this)
            .setTitle(judul)
            .setItems(arrayOf("Kamera", "Galeri")) { _, pilihan ->
                if (pilihan == 0) mintaKamera(type) else bukaGaleri(type)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun bukaGaleri(type: String) {
        pendingUploadType = type
        pickImageLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    private fun mintaKamera(type: String) {
        pendingUploadType = type
        val izin = Manifest.permission.CAMERA
        when {
            ContextCompat.checkSelfPermission(this, izin) == PackageManager.PERMISSION_GRANTED ->
                bukaKamera()

            !pernahMintaIzinKamera() || shouldShowRequestPermissionRationale(izin) ->
                tampilkanAlasanKamera {
                    tandaiPernahMintaIzinKamera()
                    mintaIzinKameraLauncher.launch(izin)
                }

            else -> tampilkanDialogIzinDiblokir()
        }
    }

    private fun tampilkanAlasanKamera(onLanjut: () -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Izin Kamera")
            .setMessage("Akses kamera diperlukan untuk memotret logo atau gambar QRIS toko. Anda juga tetap bisa memilih gambar dari galeri.")
            .setPositiveButton("Lanjutkan") { _, _ -> onLanjut() }
            .setNegativeButton("Galeri") { _, _ -> bukaGaleri(pendingUploadType) }
            .setNeutralButton("Batal", null)
            .show()
    }

    private fun tanganiIzinKameraDitolak() {
        if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            tampilkanDialogIzinDiblokir()
        } else {
            MaterialAlertDialogBuilder(this)
                .setTitle("Izin Kamera Ditolak")
                .setMessage("Tanpa izin kamera, Anda masih dapat mengunggah logo atau QRIS dari galeri.")
                .setPositiveButton("Galeri") { _, _ -> bukaGaleri(pendingUploadType) }
                .setNegativeButton("Tutup", null)
                .show()
        }
    }

    private fun tampilkanDialogIzinDiblokir() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Izin Kamera Diblokir")
            .setMessage("Izin kamera dinonaktifkan. Aktifkan melalui Pengaturan aplikasi, atau pilih gambar dari galeri.")
            .setPositiveButton("Buka Pengaturan") { _, _ ->
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")
                    )
                )
            }
            .setNegativeButton("Galeri") { _, _ -> bukaGaleri(pendingUploadType) }
            .setNeutralButton("Tutup", null)
            .show()
    }

    private fun pernahMintaIzinKamera(): Boolean =
        prefsIzin.getBoolean(KEY_PERNAH_MINTA_KAMERA, false)

    private fun tandaiPernahMintaIzinKamera() {
        prefsIzin.edit().putBoolean(KEY_PERNAH_MINTA_KAMERA, true).apply()
    }

    private fun bukaKamera() {
        val intentKamera = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intentKamera.resolveActivity(packageManager) == null) {
            toast("Kamera tidak tersedia di perangkat ini")
            bukaGaleri(pendingUploadType)
            return
        }

        val folder = File(cacheDir, "camera").apply { mkdirs() }
        val file = File(folder, "foto_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        cameraUri = uri
        try {
            takePictureLauncher.launch(uri)
        } catch (_: Exception) {
            toast("Kamera tidak tersedia di perangkat ini")
            bukaGaleri(pendingUploadType)
        }
    }

    private fun prosesGambar(type: String, uri: Uri) {
        lifecycleScope.launch {
            val gambar = withContext(Dispatchers.IO) { kompresGambar(uri) }
            if (gambar == null) {
                toast("Gagal memproses gambar")
                return@launch
            }
            if (gambar.bytes.size > 2 * 1024 * 1024) {
                toast("Ukuran gambar maksimal 2 MB setelah kompresi")
                return@launch
            }

            val preview = withContext(Dispatchers.IO) {
                BitmapFactory.decodeByteArray(gambar.bytes, 0, gambar.bytes.size)
            }
            if (preview != null) {
                previewGambar(type, preview)
            }

            if (isEditMode && !session.token.isNullOrBlank()) {
                val ok = uploadImageToServer(session.bearerToken(), type, gambar)
                if (ok) {
                    updateStatus(type, "Terunggah")
                    toast(if (type == "logo") "Logo berhasil diunggah" else "QRIS berhasil diunggah")
                }
            } else {
                if (type == "logo") pendingLogo = gambar else pendingQris = gambar
                updateStatus(type, "Dipilih")
            }
        }
    }

    private fun kompresGambar(uri: Uri): GambarSiap? {
        return try {
            val mimeAwal = contentResolver.getType(uri).orEmpty().lowercase()
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_DIMENSI * 2) {
                sample *= 2
            }

            val opsi = BitmapFactory.Options().apply { inSampleSize = sample }
            var bitmap = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opsi)
            } ?: return null

            val orientasi = try {
                contentResolver.openInputStream(uri)?.use {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            bitmap = putarBitmap(bitmap, orientasi)
            val sisiTerpanjang = max(bitmap.width, bitmap.height)
            if (sisiTerpanjang > MAX_DIMENSI) {
                val rasio = MAX_DIMENSI.toFloat() / sisiTerpanjang
                val diperkecil = Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * rasio).toInt().coerceAtLeast(1),
                    (bitmap.height * rasio).toInt().coerceAtLeast(1),
                    true
                )
                if (diperkecil !== bitmap) bitmap.recycle()
                bitmap = diperkecil
            }

            val png = mimeAwal.contains("png") || bounds.outMimeType?.contains("png") == true
            val output = ByteArrayOutputStream()
            if (png) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            } else {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
            }
            bitmap.recycle()

            GambarSiap(
                bytes = output.toByteArray(),
                mime = if (png) "image/png" else "image/jpeg",
                ekstensi = if (png) "png" else "jpg"
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun putarBitmap(bitmap: Bitmap, orientasi: Int): Bitmap {
        val derajat = when (orientasi) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(derajat) }
        val hasil = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (hasil !== bitmap) bitmap.recycle()
        return hasil
    }

    private fun previewGambar(type: String, bitmap: Bitmap) {
        if (type == "logo") {
            binding.ivLogoToko.imageTintList = null
            binding.ivLogoToko.setImageBitmap(bitmap)
        } else {
            binding.ivQrisToko.imageTintList = null
            binding.ivQrisToko.setImageBitmap(bitmap)
        }
    }

    private fun updateStatus(type: String, teks: String) {
        if (type == "logo") {
            binding.tvStatusLogo.text = teks
        } else {
            binding.tvStatusQris.text = teks
        }
    }

    private suspend fun uploadImageToServer(
        bearer: String,
        type: String,
        gambar: GambarSiap
    ): Boolean {
        return try {
            val typeBody = type.toRequestBody("text/plain".toMediaTypeOrNull())
            val fileBody = gambar.bytes.toRequestBody(gambar.mime.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData(
                "file",
                "${type}.${gambar.ekstensi}",
                fileBody
            )
            val res = RetrofitClient.api.uploadTokoImage(bearer, typeBody, part)
            if (!res.success) {
                toast(res.message.ifEmpty { "Gagal mengunggah $type" })
            }
            res.success
        } catch (e: Exception) {
            toast(e.pesanRamah())
            false
        }
    }

    private fun setupEditMode() {
        binding.llStepIndicator.visibility = View.GONE
        binding.tvStepNumber.visibility = View.GONE
        binding.tvHeaderTitle.text = "Ubah profil toko"
        binding.tvLabelPin.text = "Masukkan PIN baru"
        binding.tvLabelKonfirmasiPin.text = "Konfirmasi PIN baru"
        binding.btnSimpanMasuk.text = "Simpan Perubahan"

        jenisUsaha = session.jenisUsaha.orEmpty()
        binding.tvChipJenisUsaha.text = jenisUsaha.ifEmpty { "Pilih jenis usaha" }
        binding.etNamaToko.setText(session.namaToko.orEmpty())
        binding.etNoHp.setText(session.noWhatsapp.orEmpty())
        binding.etNoHp.isEnabled = false
        binding.etNoHp.alpha = 0.7f

        binding.chipJenisUsaha.setOnClickListener {
            val intent = Intent(this, PilihJenisUsahaActivity::class.java).apply {
                putExtra("mode_edit", true)
                putExtra("jenis_usaha", jenisUsaha)
            }
            pilihJenisLauncher.launch(intent)
        }

        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.getToko(session.bearerToken())
                val toko = res.data
                if (res.success && toko != null) {
                    binding.etNamaToko.setText(toko.namaToko)
                    binding.etNoHp.setText(toko.no)
                    binding.etAlamatToko.setText(toko.alamat.orEmpty())
                    binding.etCatatanStruk.setText(toko.catatanKakiNota.orEmpty())
                    jenisUsaha = toko.jenisUsaha
                    binding.tvChipJenisUsaha.text = jenisUsaha.ifEmpty { "Pilih jenis usaha" }
                    if (!toko.logoPath.isNullOrBlank()) {
                        binding.tvStatusLogo.text = "Sudah ada"
                    }
                    if (!toko.qrisImagePath.isNullOrBlank()) {
                        binding.tvStatusQris.text = "Sudah ada"
                    }
                }
            } catch (e: Exception) {
                toast(e.pesanRamah())
            }
        }
    }

    private fun simpanPerubahan(
        nama: String,
        jenis: String,
        alamat: String,
        catatan: String,
        pinBaru: String?
    ) {
        val btn = binding.btnSimpanMasuk
        btn.isEnabled = false
        btn.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val res = RetrofitClient.api.updateToko(
                    session.bearerToken(),
                    UpdateTokoRequest(
                        namaToko = nama,
                        jenisUsaha = jenis,
                        alamat = alamat,
                        catatanKakiNota = catatan,
                        pin = pinBaru
                    )
                )
                if (res.success) {
                    session.updateProfilToko(nama, jenis)
                    toast(res.message.ifEmpty { "Profil toko berhasil diperbarui" })
                    finish()
                } else {
                    toast(res.message.ifEmpty { "Gagal memperbarui profil toko" })
                }
            } catch (e: Exception) {
                toast(e.pesanRamah())
            } finally {
                btn.isEnabled = true
                btn.alpha = 1f
            }
        }
    }

    private fun daftar(
        nama: String,
        jenis: String,
        no: String,
        pin: String,
        alamat: String,
        catatan: String
    ) {
        val btn = binding.btnSimpanMasuk
        btn.isEnabled = false
        btn.alpha = 0.6f

        lifecycleScope.launch {
            try {
                val response = repo.register(
                    RegisterRequest(
                        namaToko = nama,
                        jenisUsaha = jenis,
                        no = no,
                        pin = pin,
                        alamat = alamat.ifEmpty { null },
                        catatanKakiNota = catatan.ifEmpty { null }
                    )
                )
                if (response.success && response.data != null) {
                    session.simpanSesi(response.data)
                    val bearer = session.bearerToken()
                    pendingLogo?.let { uploadImageToServer(bearer, "logo", it) }
                    pendingQris?.let { uploadImageToServer(bearer, "qris", it) }
                    toast(response.message.ifEmpty { "Toko berhasil didaftarkan" })
                    startActivity(Intent(this@ProfilTokoActivity, SuksesRegistrasiActivity::class.java))
                    finish()
                } else {
                    toast(response.message.ifEmpty { "Gagal mendaftarkan toko" })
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

    companion object {
        private const val MAX_DIMENSI = 1280
        private const val KEY_PERNAH_MINTA_KAMERA = "pernah_minta_kamera"
    }
}
