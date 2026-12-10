# NotaKu API

Base URL contoh: `http://<host>/api`

Format respons JSON:
- Sukses: `{"success": true, "message": "...", "data": {...}}`
- Gagal: `{"success": false, "message": "..."}`

## Auth

### POST /auth/register
Body (JSON):
```json
{
  "nama_toko": "Toko Berkah",
  "jenis_usaha": "Warung Sembako",
  "no_whatsapp": "081234567890",
  "pin": "1234",
  "alamat": "Jl. Merdeka No. 12",
  "catatan_kaki_nota": "Terima kasih"
}
```
Sukses `201`:
```json
{
  "success": true,
  "message": "Toko berhasil didaftarkan",
  "data": {
    "token": "<token>",
    "toko": {
      "id_toko": 1,
      "nama_toko": "Toko Berkah",
      "jenis_usaha": "Warung Sembako",
      "no_whatsapp": "081234567890"
    }
  }
}
```
Error: `409` nomor sudah terdaftar, `422` validasi gagal.

### POST /auth/login
Body:
```json
{ "no_whatsapp": "081234567890", "pin": "1234" }
```
Sukses `200`: `data` berisi `{ token, toko, pengaturan }`.
Error: `401` nomor/PIN salah, `422` kosong.

## Toko
Semua endpoint butuh header: `Authorization: Bearer <token>`

- `GET /toko` — ambil data toko
- `PUT /toko` — update `nama_toko`, `jenis_usaha`, `alamat`, `catatan_kaki_nota`
- `POST /toko/upload` — multipart: `type=logo|qris`, `file=<gambar>` (JPG/PNG, maks 2 MB)
