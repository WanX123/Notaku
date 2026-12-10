# NotaKu

Aplikasi kasir/nota sederhana untuk UMKM. Repo ini adalah **monorepo** yang berisi aplikasi Android dan API backend (PHP + MySQL).

## Struktur
- `android/` — aplikasi Android (Kotlin, ViewBinding, Retrofit + Gson)
- `backend/` — REST API (PHP, PDO MySQL, tanpa framework)
- `docs/` — dokumentasi (kontrak API)

## Prasyarat
- Android Studio (SDK + emulator / perangkat fisik)
- XAMPP (Apache + MySQL) atau PHP 8

## Menjalankan Backend
Via XAMPP (Apache):
- Salin folder `backend/` ke `htdocs` (atau set alias/vhost), lalu akses `http://localhost/<folder>/api/`.

Via PHP built-in server:
```
cd backend
php -S 0.0.0.0:8000 index.php
```

Buat database:
```
mysql -u root -e "CREATE DATABASE IF NOT EXISTS db_notaku"
```
Impor skema (file SQL dibagikan terpisah/manual).

## Menjalankan Android
1. Buka folder `android/` di Android Studio.
2. Sesuaikan `BASE_URL` (lihat di bawah).
3. Build & Run.

### BASE_URL per mesin
- Emulator resmi: `http://10.0.2.2/NotaKu-Baru/api/`
- HP / MuMu: `http://<IP-LAN-laptop>:8000/api/`

Diatur di `android/app/src/main/java/com/example/notaku/data/RetrofitClient.kt`.

## Catatan
- `android/local.properties` (berisi path SDK) tidak di-commit.
- Folder `backend/uploads/` dibuat otomatis saat upload logo/QRIS.
