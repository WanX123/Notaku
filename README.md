# NotaKu

Aplikasi kasir Android (Kotlin) dengan backend PHP dan MySQL untuk tugas P12.

## Fitur

- Kelola barang, kategori, dan transaksi penjualan.
- Pembayaran tunai dan QRIS.
- Kamera/galeri untuk mengunggah logo dan gambar QRIS toko.
- Peringatan stok menipis langsung di layar setelah transaksi.
- Notifikasi pengecekan stok menipis harian dengan WorkManager.
- Pengaturan batas minimum stok per barang dan jam pengecekan harian.

## Struktur

- `app/` - aplikasi Android Kotlin.
- `database/` - backend REST API PHP dan dump database `db_notaku.sql`.
- `gradle/` - konfigurasi Gradle wrapper.

## Menjalankan Backend

1. Pastikan Apache dan MySQL XAMPP berjalan.
2. Buat database bernama `db_notaku` di phpMyAdmin.
3. Import file `database/db_notaku.sql` ke database tersebut.
4. Sesuaikan kredensial di `database/database.php` bila berbeda (default: `root` tanpa password).
5. Jalankan backend dengan salah satu cara:
   - Salin folder `database` ke `C:\xampp\htdocs\NotaKu-Baru`, lalu akses `http://localhost/NotaKu-Baru/api/`.
   - Atau dari root project jalankan `C:\xampp\php\php.exe -S 0.0.0.0:8000 -t database database/index.php`.

## Menjalankan Android

1. Buka folder root project di Android Studio.
2. Sesuaikan `BASE_URL` di `app/src/main/java/com/example/notaku/data/RetrofitClient.kt`.
   - Default: `http://10.0.2.2:8000/api/` untuk emulator dengan backend `php -S` di port 8000.
   - Jika memakai XAMPP subfolder, gunakan `http://10.0.2.2/NotaKu-Baru/api/`.
3. Build dan jalankan aplikasi.

## Catatan

`database/db_notaku.sql` sudah memuat seluruh skema terbaru, termasuk batas minimum stok, pengaturan notifikasi, serta timestamp logo dan QRIS.
