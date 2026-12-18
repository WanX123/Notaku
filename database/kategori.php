<?php

function handleKategori(?int $id, string $method): void
{
    $idToko = requireAuth();
    $pdo    = getDbConnection();

    if ($id === null && $method === 'GET') {
        $stmt = $pdo->prepare('SELECT id_kategori, nama_kategori FROM kategori WHERE id_toko = ? ORDER BY id_kategori ASC');
        $stmt->execute([$idToko]);
        jsonSuccess($stmt->fetchAll());
    }

    if ($id === null && $method === 'POST') {
        $in   = getJsonInput();
        $nama = trim((string) ($in['nama_kategori'] ?? ''));
        if ($nama === '') {
            jsonError('Nama kategori wajib diisi', 422);
        }
        $stmt = $pdo->prepare('INSERT INTO kategori (id_toko, nama_kategori) VALUES (?, ?)');
        $stmt->execute([$idToko, $nama]);
        jsonSuccess(['id_kategori' => (int) $pdo->lastInsertId(), 'nama_kategori' => $nama], 'Kategori ditambahkan', 201);
    }

    if ($id !== null && $method === 'DELETE') {
        try {
            $stmt = $pdo->prepare('DELETE FROM kategori WHERE id_kategori = ? AND id_toko = ?');
            $stmt->execute([$id, $idToko]);
            if ($stmt->rowCount() === 0) {
                jsonError('Kategori tidak ditemukan', 404);
            }
            jsonSuccess(null, 'Kategori dihapus');
        } catch (PDOException) {
            jsonError('Kategori masih dipakai oleh barang', 409);
        }
    }

    jsonError('Endpoint kategori tidak ditemukan', 404);
}
