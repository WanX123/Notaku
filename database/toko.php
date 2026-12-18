<?php

function handleToko(?string $action, string $method): void
{
    $idToko = requireAuth();
    $pdo    = getDbConnection();

    if ($action === null && $method === 'GET') {
        $stmt = $pdo->prepare(
            'SELECT id_toko, nama_toko, jenis_usaha, no_whatsapp, alamat, logo_path, catatan_kaki_nota,
                    qris_image_path, logo_updated_at, qris_updated_at
             FROM toko WHERE id_toko = ? LIMIT 1'
        );
        $stmt->execute([$idToko]);
        $toko = $stmt->fetch();
        if (!$toko) {
            jsonError('Toko tidak ditemukan', 404);
        }
        jsonSuccess($toko);
    }

    if ($action === null && $method === 'PUT') {
        $in = getJsonInput();
        $fields = [];
        $params = [];

        foreach (['nama_toko', 'jenis_usaha', 'alamat', 'catatan_kaki_nota'] as $col) {
            if (array_key_exists($col, $in)) {
                $fields[] = "{$col} = ?";
                $params[] = trim((string) $in[$col]);
            }
        }

        if (empty($fields)) {
            jsonError('Tidak ada data yang diperbarui', 422);
        }

        $params[] = $idToko;
        $sql = 'UPDATE toko SET ' . implode(', ', $fields) . ' WHERE id_toko = ?';
        $pdo->prepare($sql)->execute($params);

        jsonSuccess(null, 'Profil toko berhasil diperbarui');
    }

    if ($action === 'upload' && $method === 'POST') {
        $type = $_POST['type'] ?? '';
        if (!in_array($type, ['logo', 'qris'], true)) {
            jsonError('Parameter type harus "logo" atau "qris"', 422);
        }
        if (empty($_FILES['file']) || $_FILES['file']['error'] !== UPLOAD_ERR_OK) {
            jsonError('File gambar wajib diunggah', 422);
        }

        $file = $_FILES['file'];
        if ($file['size'] > 2 * 1024 * 1024) {
            jsonError('Ukuran gambar maksimal 2 MB', 422);
        }

        $info  = @getimagesize($file['tmp_name']);
        $finfo = new finfo(FILEINFO_MIME_TYPE);
        $mime  = $finfo->file($file['tmp_name']);
        $mimeMap = ['image/jpeg' => 'jpg', 'image/png' => 'png'];
        if ($info === false || !isset($mimeMap[$mime])) {
            jsonError('File harus berupa gambar JPG atau PNG yang valid', 422);
        }
        if ((int) $info[0] > 4000 || (int) $info[1] > 4000) {
            jsonError('Dimensi gambar terlalu besar', 422);
        }

        $ext    = $mimeMap[$mime];
        $subDir = $type === 'logo' ? 'logos' : 'qris';
        $dir    = __DIR__ . "/uploads/{$subDir}";
        if (!is_dir($dir)) {
            mkdir($dir, 0775, true);
        }

        $filename = bin2hex(random_bytes(16)) . ".{$ext}";
        $dest     = "{$dir}/{$filename}";
        if (!move_uploaded_file($file['tmp_name'], $dest)) {
            jsonError('Gagal menyimpan file gambar', 500);
        }

        $relativePath    = "uploads/{$subDir}/{$filename}";
        $column          = $type === 'logo' ? 'logo_path' : 'qris_image_path';
        $timestampColumn = $type === 'logo' ? 'logo_updated_at' : 'qris_updated_at';
        $pdo->prepare(
            "UPDATE toko SET {$column} = ?, {$timestampColumn} = NOW() WHERE id_toko = ?"
        )->execute([$relativePath, $idToko]);

        jsonSuccess(
            ['path' => $relativePath, 'mime' => $mime],
            ucfirst($type) . ' berhasil diunggah'
        );
    }

    jsonError('Endpoint toko tidak ditemukan', 404);
}
