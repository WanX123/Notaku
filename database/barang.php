<?php

function handleBarang(?int $id, string $method): void
{
    $idToko = requireAuth();
    $pdo    = getDbConnection();

    if ($id === null && $method === 'GET') {
        $sql = 'SELECT b.id_barang, b.id_kategori, k.nama_kategori, b.nama_barang,
                       b.harga_jual, b.stok, b.stok_minimum, b.satuan, b.lacak_stok
                FROM barang b
                INNER JOIN kategori k ON k.id_kategori = b.id_kategori
                WHERE k.id_toko = ? AND b.is_aktif = 1';
        $params = [$idToko];

        if (!empty($_GET['id_kategori'])) {
            $sql     .= ' AND b.id_kategori = ?';
            $params[] = (int) $_GET['id_kategori'];
        }
        if (!empty($_GET['q'])) {
            $sql     .= ' AND b.nama_barang LIKE ?';
            $params[] = '%' . trim((string) $_GET['q']) . '%';
        }
        if (!empty($_GET['stok_menipis'])) {
            $sql .= ' AND b.lacak_stok = 1 AND b.stok <= b.stok_minimum';
        }
        $sql .= !empty($_GET['stok_menipis'])
            ? ' ORDER BY b.stok ASC, b.nama_barang ASC'
            : ' ORDER BY b.id_barang DESC';

        $stmt = $pdo->prepare($sql);
        $stmt->execute($params);
        jsonSuccess($stmt->fetchAll());
    }

    if ($id === null && $method === 'POST') {
        $in         = getJsonInput();
        $idKategori = (int) ($in['id_kategori'] ?? 0);
        $nama       = trim((string) ($in['nama_barang'] ?? ''));
        $harga      = (int) ($in['harga_jual'] ?? 0);
        $stok       = (int) ($in['stok'] ?? 0);
        $stokMin    = array_key_exists('stok_minimum', $in) ? max(0, (int) $in['stok_minimum']) : 5;
        $satuan     = trim((string) ($in['satuan'] ?? 'pcs')) ?: 'pcs';
        $lacakStok  = array_key_exists('lacak_stok', $in) ? (int) (bool) $in['lacak_stok'] : 1;

        if ($idKategori <= 0 || $nama === '' || $harga < 0) {
            jsonError('Kategori, nama barang, dan harga jual valid wajib diisi', 422);
        }

        // Pastikan kategori milik toko ini
        $kat = $pdo->prepare('SELECT id_kategori FROM kategori WHERE id_kategori = ? AND id_toko = ? LIMIT 1');
        $kat->execute([$idKategori, $idToko]);
        if (!$kat->fetch()) {
            jsonError('Kategori tidak ditemukan', 404);
        }

        $stmt = $pdo->prepare(
            'INSERT INTO barang (id_kategori, nama_barang, harga_jual, stok, stok_minimum, satuan, lacak_stok)
             VALUES (?, ?, ?, ?, ?, ?, ?)'
        );
        $stmt->execute([$idKategori, $nama, $harga, $stok, $stokMin, $satuan, $lacakStok]);

        jsonSuccess(['id_barang' => (int) $pdo->lastInsertId()], 'Barang berhasil ditambahkan', 201);
    }

    if ($id !== null && $method === 'PUT') {
        $in = getJsonInput();
        $fields = [];
        $params = [];

        if (array_key_exists('id_kategori', $in)) {
            $fields[] = 'b.id_kategori = ?';
            $params[] = (int) $in['id_kategori'];
        }
        if (array_key_exists('nama_barang', $in)) {
            $fields[] = 'b.nama_barang = ?';
            $params[] = trim((string) $in['nama_barang']);
        }
        if (array_key_exists('harga_jual', $in)) {
            $fields[] = 'b.harga_jual = ?';
            $params[] = (int) $in['harga_jual'];
        }
        if (array_key_exists('stok', $in)) {
            $fields[] = 'b.stok = ?';
            $params[] = (int) $in['stok'];
        }
        if (array_key_exists('stok_minimum', $in)) {
            $fields[] = 'b.stok_minimum = ?';
            $params[] = max(0, (int) $in['stok_minimum']);
        }
        if (array_key_exists('satuan', $in)) {
            $fields[] = 'b.satuan = ?';
            $params[] = trim((string) $in['satuan']);
        }
        if (array_key_exists('lacak_stok', $in)) {
            $fields[] = 'b.lacak_stok = ?';
            $params[] = (int) (bool) $in['lacak_stok'];
        }

        if (empty($fields)) {
            jsonError('Tidak ada data yang diperbarui', 422);
        }

        $params[] = $id;
        $params[] = $idToko;
        $sql = 'UPDATE barang b
                INNER JOIN kategori k ON k.id_kategori = b.id_kategori
                SET ' . implode(', ', $fields) . '
                WHERE b.id_barang = ? AND k.id_toko = ? AND b.is_aktif = 1';
        $stmt = $pdo->prepare($sql);
        $stmt->execute($params);

        jsonSuccess(null, 'Barang berhasil diperbarui');
    }

    if ($id !== null && $method === 'DELETE') {
        // Soft delete agar riwayat detail_nota tetap aman
        $stmt = $pdo->prepare(
            'UPDATE barang b
             INNER JOIN kategori k ON k.id_kategori = b.id_kategori
             SET b.is_aktif = 0
             WHERE b.id_barang = ? AND k.id_toko = ?'
        );
        $stmt->execute([$id, $idToko]);
        if ($stmt->rowCount() === 0) {
            jsonError('Barang tidak ditemukan', 404);
        }
        jsonSuccess(null, 'Barang berhasil dihapus');
    }

    jsonError('Endpoint barang tidak ditemukan', 404);
}
