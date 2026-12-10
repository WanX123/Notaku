<?php

function handleNota(?int $id, ?string $subAction, string $method): void
{
    $idToko = requireAuth();
    $pdo    = getDbConnection();

    // GET /api/nota?periode=hari|minggu|bulan&q=...
    if ($id === null && $method === 'GET') {
        $where  = ['id_toko = ?'];
        $params = [$idToko];

        $periode = $_GET['periode'] ?? '';
        if ($periode === 'hari') {
            $where[] = 'DATE(tanggal_transaksi) = CURDATE()';
        } elseif ($periode === 'minggu') {
            $where[] = 'YEARWEEK(tanggal_transaksi, 1) = YEARWEEK(CURDATE(), 1)';
        } elseif ($periode === 'bulan') {
            $where[] = 'YEAR(tanggal_transaksi) = YEAR(CURDATE()) AND MONTH(tanggal_transaksi) = MONTH(CURDATE())';
        }

        if (!empty($_GET['q'])) {
            $q        = '%' . trim((string) $_GET['q']) . '%';
            $where[]  = '(nomor_nota LIKE ? OR nama_pelanggan LIKE ?)';
            $params[] = $q;
            $params[] = $q;
        }

        $whereSql = implode(' AND ', $where);

        $listStmt = $pdo->prepare("SELECT * FROM nota WHERE {$whereSql} ORDER BY id_nota DESC LIMIT 100");
        $listStmt->execute($params);
        $items = $listStmt->fetchAll();

        $sumStmt = $pdo->prepare(
            "SELECT COUNT(*) AS total_nota, COALESCE(SUM(total_bayar), 0) AS total_omzet
             FROM nota WHERE {$whereSql} AND status_pembayaran = 'LUNAS'"
        );
        $sumStmt->execute($params);
        $summary = $sumStmt->fetch();

        jsonSuccess([
            'ringkasan' => [
                'total_nota'  => (int) $summary['total_nota'],
                'total_omzet' => (int) $summary['total_omzet'],
            ],
            'items' => $items,
        ]);
    }

    // GET /api/nota/{id}
    if ($id !== null && $subAction === null && $method === 'GET') {
        $stmt = $pdo->prepare('SELECT * FROM nota WHERE id_nota = ? AND id_toko = ? LIMIT 1');
        $stmt->execute([$id, $idToko]);
        $nota = $stmt->fetch();
        if (!$nota) {
            jsonError('Nota tidak ditemukan', 404);
        }

        $detStmt = $pdo->prepare('SELECT * FROM detail_nota WHERE id_nota = ? ORDER BY id_detail ASC');
        $detStmt->execute([$id]);
        $nota['items'] = $detStmt->fetchAll();

        jsonSuccess($nota);
    }

    // POST /api/nota
    if ($id === null && $method === 'POST') {
        $in            = getJsonInput();
        $namaPelanggan = trim((string) ($in['nama_pelanggan'] ?? ''));
        $diskon        = max(0, (int) ($in['diskon'] ?? 0));
        $metode        = strtoupper(trim((string) ($in['metode_pembayaran'] ?? 'TUNAI')));
        $uangDiterima  = max(0, (int) ($in['uang_diterima'] ?? 0));
        $status        = strtoupper(trim((string) ($in['status_pembayaran'] ?? 'LUNAS')));
        $items         = $in['items'] ?? [];

        if (!in_array($metode, ['TUNAI', 'QRIS', 'TRANSFER'], true)) {
            jsonError('Metode pembayaran tidak valid', 422);
        }
        if (!in_array($status, ['LUNAS', 'MENUNGGU', 'BATAL'], true)) {
            jsonError('Status pembayaran tidak valid', 422);
        }
        if (!is_array($items) || empty($items)) {
            jsonError('Daftar barang tidak boleh kosong', 422);
        }

        $pdo->beginTransaction();
        try {
            $subtotal     = 0;
            $resolvedRows = [];

            $barangStmt = $pdo->prepare(
                'SELECT b.id_barang, b.nama_barang, b.harga_jual, b.stok, b.lacak_stok
                 FROM barang b
                 INNER JOIN kategori k ON k.id_kategori = b.id_kategori
                 WHERE b.id_barang = ? AND k.id_toko = ? AND b.is_aktif = 1
                 LIMIT 1'
            );
            $kurangiStokStmt = $pdo->prepare('UPDATE barang SET stok = GREATEST(0, stok - ?) WHERE id_barang = ?');

            foreach ($items as $item) {
                $idBarang = (int) ($item['id_barang'] ?? 0);
                $qty      = max(1, (int) ($item['qty'] ?? 1));

                $barangStmt->execute([$idBarang, $idToko]);
                $b = $barangStmt->fetch();
                if (!$b) {
                    throw new RuntimeException("Barang ID {$idBarang} tidak ditemukan");
                }

                $harga        = (int) $b['harga_jual'];
                $subtotalItem = $harga * $qty;
                $subtotal    += $subtotalItem;

                $resolvedRows[] = [
                    'id_barang'             => $idBarang,
                    'qty'                   => $qty,
                    'nama_barang_snapshot'  => $b['nama_barang'],
                    'harga_satuan_snapshot' => $harga,
                    'subtotal_item'         => $subtotalItem,
                ];

                if ((int) $b['lacak_stok'] === 1 && $status !== 'BATAL') {
                    $kurangiStokStmt->execute([$qty, $idBarang]);
                }
            }

            $totalBayar = max(0, $subtotal - $diskon);
            $kembalian  = $metode === 'TUNAI' ? max(0, $uangDiterima - $totalBayar) : 0;

            // Generate nomor nota unik per toko: NOTA-YYYY-XXXX
            $tahun = date('Y');
            $cntStmt = $pdo->prepare('SELECT COUNT(*) FROM nota WHERE id_toko = ? AND YEAR(tanggal_transaksi) = ?');
            $cntStmt->execute([$idToko, $tahun]);
            $urut      = ((int) $cntStmt->fetchColumn()) + 1;
            $nomorNota = sprintf('NOTA-%s-%04d', $tahun, $urut);

            $notaStmt = $pdo->prepare(
                'INSERT INTO nota (id_toko, nomor_nota, nama_pelanggan, subtotal, diskon, total_bayar,
                                   metode_pembayaran, uang_diterima, kembalian, status_pembayaran)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
            );
            $notaStmt->execute([
                $idToko,
                $nomorNota,
                $namaPelanggan !== '' ? $namaPelanggan : null,
                $subtotal,
                $diskon,
                $totalBayar,
                $metode,
                $uangDiterima,
                $kembalian,
                $status,
            ]);
            $idNota = (int) $pdo->lastInsertId();

            $detStmt = $pdo->prepare(
                'INSERT INTO detail_nota (id_nota, id_barang, qty, nama_barang_snapshot, harga_satuan_snapshot, subtotal_item)
                 VALUES (?, ?, ?, ?, ?, ?)'
            );
            foreach ($resolvedRows as $row) {
                $detStmt->execute([
                    $idNota,
                    $row['id_barang'],
                    $row['qty'],
                    $row['nama_barang_snapshot'],
                    $row['harga_satuan_snapshot'],
                    $row['subtotal_item'],
                ]);
            }

            $pdo->commit();
        } catch (Throwable $e) {
            $pdo->rollBack();
            jsonError('Gagal menyimpan nota: ' . $e->getMessage(), 400);
        }

        jsonSuccess([
            'id_nota'     => $idNota,
            'nomor_nota'  => $nomorNota,
            'subtotal'    => $subtotal,
            'diskon'      => $diskon,
            'total_bayar' => $totalBayar,
            'kembalian'   => $kembalian,
        ], 'Nota berhasil disimpan', 201);
    }

    // PATCH /api/nota/{id}/status
    if ($id !== null && $subAction === 'status' && $method === 'PATCH') {
        $in     = getJsonInput();
        $status = strtoupper(trim((string) ($in['status_pembayaran'] ?? '')));
        if (!in_array($status, ['LUNAS', 'MENUNGGU', 'BATAL'], true)) {
            jsonError('Status pembayaran harus LUNAS, MENUNGGU, atau BATAL', 422);
        }

        $stmt = $pdo->prepare('UPDATE nota SET status_pembayaran = ? WHERE id_nota = ? AND id_toko = ?');
        $stmt->execute([$status, $id, $idToko]);
        if ($stmt->rowCount() === 0) {
            jsonError('Nota tidak ditemukan', 404);
        }

        jsonSuccess(['status_pembayaran' => $status], 'Status pembayaran diperbarui');
    }

    jsonError('Endpoint nota tidak ditemukan', 404);
}
