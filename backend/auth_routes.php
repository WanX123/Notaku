<?php

function handleAuth(string $action, string $method): void
{
    $pdo = getDbConnection();

    if ($action === 'register' && $method === 'POST') {
        $in = getJsonInput();
        $namaToko    = trim((string) ($in['nama_toko'] ?? ''));
        $jenisUsaha  = trim((string) ($in['jenis_usaha'] ?? ''));
        $noWa        = normalizePhone((string) ($in['no_whatsapp'] ?? ''));
        $pin         = trim((string) ($in['pin'] ?? ''));
        $alamat      = trim((string) ($in['alamat'] ?? ''));
        $catatanKaki = trim((string) ($in['catatan_kaki_nota'] ?? 'Terima kasih atas kunjungan Anda'));

        if ($namaToko === '' || $jenisUsaha === '' || strlen($noWa) < 10 || strlen($noWa) > 15) {
            jsonError('Nama toko, jenis usaha, dan nomor WhatsApp (10-15 digit) wajib diisi', 422);
        }
        if (!preg_match('/^\d{4,6}$/', $pin)) {
            jsonError('PIN harus berupa 4 sampai 6 digit angka', 422);
        }

        $cek = $pdo->prepare('SELECT id_toko FROM toko WHERE no_whatsapp = ? LIMIT 1');
        $cek->execute([$noWa]);
        if ($cek->fetch()) {
            jsonError('Nomor WhatsApp sudah terdaftar, silakan masuk', 409);
        }

        $pinHash = password_hash($pin, PASSWORD_BCRYPT);

        $pdo->beginTransaction();
        try {
            $stmt = $pdo->prepare(
                'INSERT INTO toko (nama_toko, jenis_usaha, no_whatsapp, pin_hash, alamat, catatan_kaki_nota)
                 VALUES (?, ?, ?, ?, ?, ?)'
            );
            $stmt->execute([$namaToko, $jenisUsaha, $noWa, $pinHash, $alamat ?: null, $catatanKaki ?: null]);
            $idToko = (int) $pdo->lastInsertId();

            $pdo->prepare('INSERT INTO pengaturan (id_toko) VALUES (?)')->execute([$idToko]);

            $katStmt = $pdo->prepare('INSERT INTO kategori (id_toko, nama_kategori) VALUES (?, ?)');
            foreach (['Umum', 'Makanan', 'Minuman'] as $kat) {
                $katStmt->execute([$idToko, $kat]);
            }

            $pdo->commit();
        } catch (Throwable $e) {
            $pdo->rollBack();
            jsonError('Gagal mendaftarkan toko: ' . $e->getMessage(), 500);
        }

        jsonSuccess([
            'token' => generateToken($idToko),
            'toko'  => [
                'id_toko'     => $idToko,
                'nama_toko'   => $namaToko,
                'jenis_usaha' => $jenisUsaha,
                'no_whatsapp' => $noWa,
            ],
        ], 'Toko berhasil didaftarkan', 201);
    }

    if ($action === 'login' && $method === 'POST') {
        $in   = getJsonInput();
        $noWa = normalizePhone((string) ($in['no_whatsapp'] ?? ''));
        $pin  = trim((string) ($in['pin'] ?? ''));

        if ($noWa === '' || $pin === '') {
            jsonError('Nomor WhatsApp dan PIN wajib diisi', 422);
        }

        $stmt = $pdo->prepare(
            'SELECT id_toko, nama_toko, jenis_usaha, no_whatsapp, pin_hash, alamat, logo_path, catatan_kaki_nota, qris_image_path
             FROM toko WHERE no_whatsapp = ? LIMIT 1'
        );
        $stmt->execute([$noWa]);
        $toko = $stmt->fetch();

        if (!$toko || !password_verify($pin, $toko['pin_hash'])) {
            jsonError('Nomor WhatsApp atau PIN salah', 401);
        }

        unset($toko['pin_hash']);

        $pengStmt = $pdo->prepare('SELECT * FROM pengaturan WHERE id_toko = ? LIMIT 1');
        $pengStmt->execute([$toko['id_toko']]);
        $pengaturan = $pengStmt->fetch() ?: null;

        jsonSuccess([
            'token'      => generateToken((int) $toko['id_toko']),
            'toko'       => $toko,
            'pengaturan' => $pengaturan,
        ], 'Login berhasil');
    }

    jsonError('Endpoint auth tidak ditemukan', 404);
}
