<?php

function getAuthSecret(): string
{
    return getenv('APP_SECRET') ?: 'notaku_dev_secret_key_change_in_prod';
}

function generateToken(int $idToko): string
{
    $payload = base64_encode(json_encode([
        'id_toko' => $idToko,
        'iat'     => time(),
    ]));
    $sig = hash_hmac('sha256', $payload, getAuthSecret());
    return $payload . '.' . $sig;
}

function requireAuth(): int
{
    $header = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? '';
    if ($header === '' && function_exists('apache_request_headers')) {
        $headers = array_change_key_case(apache_request_headers(), CASE_LOWER);
        $header  = $headers['authorization'] ?? '';
    }
    if (!preg_match('/^Bearer\s+(.+)$/i', $header, $matches)) {
        jsonError('Token autentikasi diperlukan', 401);
    }

    $parts = explode('.', $matches[1], 2);
    if (count($parts) !== 2) {
        jsonError('Token tidak valid', 401);
    }

    [$payload, $sig] = $parts;
    $expected = hash_hmac('sha256', $payload, getAuthSecret());
    if (!hash_equals($expected, $sig)) {
        jsonError('Token tidak valid', 401);
    }

    $data = json_decode(base64_decode($payload), true);
    if (!is_array($data) || empty($data['id_toko'])) {
        jsonError('Token tidak valid', 401);
    }

    $idToko = (int) $data['id_toko'];
    $stmt   = getDbConnection()->prepare('SELECT 1 FROM toko WHERE id_toko = ? LIMIT 1');
    $stmt->execute([$idToko]);
    if (!$stmt->fetchColumn()) {
        jsonError('Sesi tidak valid, silakan masuk kembali', 401);
    }

    return $idToko;
}
