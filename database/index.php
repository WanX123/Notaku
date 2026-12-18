<?php

declare(strict_types=1);

header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

require_once __DIR__ . '/database.php';
require_once __DIR__ . '/response.php';
require_once __DIR__ . '/auth.php';
require_once __DIR__ . '/auth_routes.php';
require_once __DIR__ . '/toko.php';
require_once __DIR__ . '/pengaturan.php';
require_once __DIR__ . '/kategori.php';
require_once __DIR__ . '/barang.php';
require_once __DIR__ . '/nota.php';

$method = $_SERVER['REQUEST_METHOD'];
$uri    = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/';

// Sajikan file gambar di /uploads secara langsung saat memakai php -S
if (PHP_SAPI === 'cli-server' && str_starts_with($uri, '/uploads/')) {
    $staticFile = realpath(__DIR__ . $uri);
    $uploadsDir = realpath(__DIR__ . '/uploads');
    $ekstensi   = $staticFile !== false ? strtolower(pathinfo($staticFile, PATHINFO_EXTENSION)) : '';
    if ($staticFile !== false && $uploadsDir !== false
        && str_starts_with($staticFile, $uploadsDir) && is_file($staticFile)
        && in_array($ekstensi, ['jpg', 'jpeg', 'png'], true)) {
        return false;
    }
    http_response_code(404);
    exit;
}

// Dukung akses lewat subfolder XAMPP (mis. /NotaKu-Baru/...)
if (PHP_SAPI !== 'cli-server') {
    $baseDir = str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? ''));
    if ($baseDir !== '/' && $baseDir !== '.' && str_starts_with($uri, $baseDir)) {
        $uri = substr($uri, strlen($baseDir)) ?: '/';
    }
}

// Dukung akses via /api/... maupun langsung /...
$uri = preg_replace('#^/api#', '', $uri) ?? $uri;
$parts = array_values(array_filter(explode('/', trim($uri, '/'))));

if (empty($parts)) {
    jsonSuccess(['service' => 'NotaKu API', 'version' => '1.0'], 'NotaKu API siap digunakan');
}

$resource = $parts[0];
$seg1     = $parts[1] ?? null;
$seg2     = $parts[2] ?? null;

match ($resource) {
    'auth'       => handleAuth((string) $seg1, $method),
    'toko'       => handleToko($seg1, $method),
    'pengaturan' => handlePengaturan($method),
    'kategori'   => handleKategori($seg1 !== null ? (int) $seg1 : null, $method),
    'barang'     => handleBarang($seg1 !== null ? (int) $seg1 : null, $method),
    'nota'       => handleNota($seg1 !== null ? (int) $seg1 : null, $seg2, $method),
    default      => jsonError('Endpoint tidak ditemukan', 404),
};
