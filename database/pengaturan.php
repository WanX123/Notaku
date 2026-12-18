<?php

function handlePengaturan(string $method): void
{
    $idToko = requireAuth();
    $pdo    = getDbConnection();

    if ($method === 'GET') {
        $stmt = $pdo->prepare('SELECT * FROM pengaturan WHERE id_toko = ? LIMIT 1');
        $stmt->execute([$idToko]);
        $row = $stmt->fetch();
        jsonSuccess($row);
    }

    if ($method === 'PUT') {
        $in = getJsonInput();
        $fields = [];
        $params = [];

        $boolCols = ['tema_gelap', 'cetak_logo', 'notif_stok'];
        $strCols  = ['nama_printer_terakhir', 'mac_address_printer', 'ukuran_kertas'];

        foreach ($boolCols as $col) {
            if (array_key_exists($col, $in)) {
                $fields[] = "{$col} = ?";
                $params[] = (int) (bool) $in[$col];
            }
        }
        foreach ($strCols as $col) {
            if (array_key_exists($col, $in)) {
                $fields[] = "{$col} = ?";
                $params[] = $in[$col] !== null ? trim((string) $in[$col]) : null;
            }
        }
        if (array_key_exists('jumlah_salinan', $in)) {
            $salinan  = max(1, (int) $in['jumlah_salinan']);
            $fields[] = 'jumlah_salinan = ?';
            $params[] = $salinan;
        }
        if (array_key_exists('jam_notif_stok', $in)) {
            $jam = trim((string) $in['jam_notif_stok']);
            if (!preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d(?::[0-5]\d)?$/', $jam)) {
                jsonError('Format jam_notif_stok harus HH:MM', 422);
            }
            $fields[] = 'jam_notif_stok = ?';
            $params[] = strlen($jam) === 5 ? $jam . ':00' : $jam;
        }

        if (empty($fields)) {
            jsonError('Tidak ada pengaturan yang diperbarui', 422);
        }

        $params[] = $idToko;
        $sql = 'UPDATE pengaturan SET ' . implode(', ', $fields) . ' WHERE id_toko = ?';
        $pdo->prepare($sql)->execute($params);

        jsonSuccess(null, 'Pengaturan berhasil diperbarui');
    }

    jsonError('Method tidak diizinkan', 405);
}
