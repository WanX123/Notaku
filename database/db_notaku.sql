-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 18 Des 2026 pada 04.06
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.3.37

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_notaku`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `barang`
--

CREATE TABLE `barang` (
  `id_barang` int(11) NOT NULL,
  `id_kategori` int(11) NOT NULL,
  `nama_barang` varchar(100) NOT NULL,
  `harga_jual` int(11) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `stok_minimum` int(11) NOT NULL DEFAULT 5,
  `satuan` varchar(20) NOT NULL DEFAULT 'pcs',
  `lacak_stok` tinyint(1) NOT NULL DEFAULT 1,
  `is_aktif` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `barang`
--

INSERT INTO `barang` (`id_barang`, `id_kategori`, `nama_barang`, `harga_jual`, `stok`, `stok_minimum`, `satuan`, `lacak_stok`, `is_aktif`) VALUES
(1, 3, 'Kopi ABC Klepon', 3000, 85, 5, 'pcs', 1, 1),
(2, 3, 'Goodday Freeze', 3500, 87, 5, 'pcs', 1, 1),
(3, 2, 'mie goreng', 2500, 142, 5, 'pcs', 1, 1),
(5, 2, 'Mie Sedap Soto', 2500, 4, 5, 'pcs', 1, 1),
(6, 5, 'gula', 15000, 10, 5, 'kg', 0, 1);

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_nota`
--

CREATE TABLE `detail_nota` (
  `id_detail` int(11) NOT NULL,
  `id_nota` int(11) NOT NULL,
  `id_barang` int(11) NOT NULL,
  `qty` int(11) NOT NULL,
  `nama_barang_snapshot` varchar(100) NOT NULL,
  `harga_satuan_snapshot` int(11) NOT NULL,
  `subtotal_item` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `detail_nota`
--

INSERT INTO `detail_nota` (`id_detail`, `id_nota`, `id_barang`, `qty`, `nama_barang_snapshot`, `harga_satuan_snapshot`, `subtotal_item`) VALUES
(1, 1, 3, 10, 'mie goreng', 2500, 25000),
(2, 2, 3, 1, 'mie goreng', 2500, 2500),
(3, 2, 2, 1, 'Goodday Freeze', 3500, 3500),
(4, 2, 1, 1, 'Kopi ABC Klepon', 3000, 3000),
(5, 3, 3, 5, 'mie goreng', 2500, 12500),
(6, 4, 2, 1, 'Goodday Freeze', 3500, 3500),
(7, 4, 1, 1, 'Kopi ABC Klepon', 3000, 3000),
(9, 6, 5, 6, 'Mie Sedap Soto', 2500, 15000),
(10, 7, 5, 6, 'Mie Sedap Soto', 2500, 15000),
(11, 8, 5, 6, 'Mie Sedap Soto', 2500, 15000),
(12, 9, 5, 6, 'Mie Sedap Soto', 2500, 15000),
(13, 10, 5, 2, 'Mie Sedap Soto', 2500, 5000),
(14, 11, 5, 2, 'Mie Sedap Soto', 2500, 5000),
(15, 11, 3, 1, 'mie goreng', 2500, 2500),
(16, 11, 2, 1, 'Goodday Freeze', 3500, 3500),
(17, 11, 1, 1, 'Kopi ABC Klepon', 3000, 3000),
(18, 12, 6, 6, 'gula', 15000, 90000),
(19, 13, 6, 6, 'gula', 15000, 90000),
(20, 14, 5, 5, 'Mie Sedap Soto', 2500, 12500),
(21, 15, 5, 2, 'Mie Sedap Soto', 2500, 5000),
(22, 16, 5, 2, 'Mie Sedap Soto', 2500, 5000),
(23, 16, 3, 1, 'mie goreng', 2500, 2500),
(25, 18, 5, 2, 'Mie Sedap Soto', 2500, 5000),
(26, 18, 1, 2, 'Kopi ABC Klepon', 3000, 6000);

-- --------------------------------------------------------

--
-- Struktur dari tabel `kategori`
--

CREATE TABLE `kategori` (
  `id_kategori` int(11) NOT NULL,
  `id_toko` int(11) NOT NULL,
  `nama_kategori` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `kategori`
--

INSERT INTO `kategori` (`id_kategori`, `id_toko`, `nama_kategori`) VALUES
(1, 1, 'Umum'),
(2, 1, 'Makanan'),
(3, 1, 'Minuman'),
(4, 2, 'Umum'),
(5, 2, 'Makanan'),
(6, 2, 'Minuman');

-- --------------------------------------------------------

--
-- Struktur dari tabel `nota`
--

CREATE TABLE `nota` (
  `id_nota` int(11) NOT NULL,
  `id_toko` int(11) NOT NULL,
  `nomor_nota` varchar(30) NOT NULL,
  `tanggal_transaksi` datetime NOT NULL DEFAULT current_timestamp(),
  `nama_pelanggan` varchar(100) DEFAULT NULL,
  `subtotal` int(11) NOT NULL,
  `diskon` int(11) NOT NULL DEFAULT 0,
  `total_bayar` int(11) NOT NULL,
  `metode_pembayaran` varchar(20) NOT NULL,
  `uang_diterima` int(11) NOT NULL DEFAULT 0,
  `kembalian` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `nota`
--

INSERT INTO `nota` (`id_nota`, `id_toko`, `nomor_nota`, `tanggal_transaksi`, `nama_pelanggan`, `subtotal`, `diskon`, `total_bayar`, `metode_pembayaran`, `uang_diterima`, `kembalian`) VALUES
(1, 1, 'NOTA-2026-0001', '2026-12-12 01:51:26', 'Wawan', 25000, 5000, 20000, 'QRIS', 20000, 0),
(2, 1, 'NOTA-2026-0002', '2026-12-12 01:55:01', 'mada', 9000, 0, 9000, 'TUNAI', 10000, 1000),
(3, 1, 'NOTA-2026-0003', '2026-12-12 02:15:54', 'diaz', 12500, 0, 12500, 'TUNAI', 14000, 1500),
(4, 1, 'NOTA-2026-0004', '2026-12-12 15:49:30', 'farel', 6500, 0, 6500, 'TUNAI', 10000, 3500),
(6, 1, 'NOTA-2026-0005', '2026-12-16 07:50:18', 'Chandra', 15000, 0, 15000, 'TUNAI', 20000, 5000),
(7, 1, 'NOTA-2026-0006', '2026-12-16 07:57:17', 'Chandra', 15000, 0, 15000, 'TUNAI', 15000, 0),
(8, 1, 'NOTA-2026-0007', '2026-12-16 11:27:59', 'diazz', 15000, 0, 15000, 'TUNAI', 20000, 5000),
(9, 1, 'NOTA-2026-0008', '2026-12-16 11:29:14', 'tes2', 15000, 0, 15000, 'TUNAI', 20000, 5000),
(10, 1, 'NOTA-2026-0009', '2026-12-16 11:30:55', 'tes3', 5000, 0, 5000, 'TUNAI', 10000, 5000),
(11, 1, 'NOTA-2026-0010', '2026-12-16 11:36:36', 'tes4', 14000, 0, 14000, 'TUNAI', 15000, 1000),
(12, 2, 'NOTA-2026-0001', '2026-12-16 12:07:52', 'eko', 90000, 0, 90000, 'TUNAI', 100000, 10000),
(13, 2, 'NOTA-2026-0002', '2026-12-16 12:08:57', 'adi', 90000, 0, 90000, 'TUNAI', 100000, 10000),
(14, 1, 'NOTA-2026-0011', '2026-12-16 12:10:15', 'tes', 12500, 0, 12500, 'TUNAI', 15000, 2500),
(15, 1, 'NOTA-2026-0012', '2026-12-16 12:12:36', 'aji', 5000, 0, 5000, 'TUNAI', 5000, 0),
(16, 1, 'NOTA-2026-0013', '2026-12-18 10:40:30', 'Pelanggan', 7500, 0, 7500, 'TUNAI', 8000, 500),
(18, 1, 'NOTA-2026-0014', '2026-12-18 11:03:20', 'plnggn', 11000, 0, 11000, 'TUNAI', 15000, 4000);

-- --------------------------------------------------------

--
-- Struktur dari tabel `pengaturan`
--

CREATE TABLE `pengaturan` (
  `id_pengaturan` int(11) NOT NULL,
  `id_toko` int(11) NOT NULL,
  `tema_gelap` tinyint(1) NOT NULL DEFAULT 0,
  `nama_printer_terakhir` varchar(100) DEFAULT NULL,
  `mac_address_printer` varchar(50) DEFAULT NULL,
  `ukuran_kertas` varchar(10) NOT NULL DEFAULT '58mm',
  `jumlah_salinan` int(11) NOT NULL DEFAULT 1,
  `cetak_logo` tinyint(1) NOT NULL DEFAULT 1,
  `notif_stok` tinyint(1) NOT NULL DEFAULT 0,
  `jam_notif_stok` time NOT NULL DEFAULT '08:00:00'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pengaturan`
--

INSERT INTO `pengaturan` (`id_pengaturan`, `id_toko`, `tema_gelap`, `nama_printer_terakhir`, `mac_address_printer`, `ukuran_kertas`, `jumlah_salinan`, `cetak_logo`, `notif_stok`, `jam_notif_stok`) VALUES
(1, 1, 0, 'Epson TM-T82X', NULL, '80mm', 1, 0, 1, '10:48:00'),
(2, 2, 0, 'RPP02N Thermal', NULL, '58mm', 1, 1, 1, '08:00:00');

-- --------------------------------------------------------

--
-- Struktur dari tabel `toko`
--

CREATE TABLE `toko` (
  `id_toko` int(11) NOT NULL,
  `nama_toko` varchar(100) NOT NULL,
  `jenis_usaha` varchar(50) NOT NULL,
  `no_whatsapp` varchar(20) NOT NULL,
  `pin_hash` varchar(255) NOT NULL,
  `alamat` text DEFAULT NULL,
  `logo_path` varchar(255) DEFAULT NULL,
  `catatan_kaki_nota` text DEFAULT NULL,
  `qris_image_path` varchar(255) DEFAULT NULL,
  `logo_updated_at` datetime DEFAULT NULL,
  `qris_updated_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `toko`
--

INSERT INTO `toko` (`id_toko`, `nama_toko`, `jenis_usaha`, `no_whatsapp`, `pin_hash`, `alamat`, `logo_path`, `catatan_kaki_nota`, `qris_image_path`, `logo_updated_at`, `qris_updated_at`) VALUES
(1, 'Toko Mada', 'Warung Sembako', '085852353711', '$2y$10$VGavd4V.9FRmDQI0CkLWJuPaijI547Olckn/bHTaLxlR9GxZMNhDG', 'Krian, Sidoarjo, Jawa Timur', 'uploads/logos/99e7f814117ae65f092a2bf89bd63f97.jpg', 'Terima Kasih Sudah Berbelanja di Toko Mada', 'uploads/qris/qris_1_1797072956.jpg', '2026-12-13 20:30:56', NULL),
(2, 'toko madura', 'Warung Sembako', '085123456789', '$2y$10$5cBBsJF8wkLf2XHTKkQTtOZGNr.RMfxfNmyr7LObKZHaz.4Yacxci', 'Jl. jalanin', 'uploads/logos/ccd479719d2344a49e98d67e05158d0b.jpg', 'Terima Kasih Kunjungan Anda', 'uploads/qris/412621c5a397ca8946bb249d2e18123e.jpg', '2026-12-16 12:05:44', '2026-12-16 12:05:44');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `barang`
--
ALTER TABLE `barang`
  ADD PRIMARY KEY (`id_barang`),
  ADD KEY `fk_barang_kategori` (`id_kategori`);

--
-- Indeks untuk tabel `detail_nota`
--
ALTER TABLE `detail_nota`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `fk_detail_nota` (`id_nota`),
  ADD KEY `fk_detail_barang` (`id_barang`);

--
-- Indeks untuk tabel `kategori`
--
ALTER TABLE `kategori`
  ADD PRIMARY KEY (`id_kategori`),
  ADD KEY `fk_kategori_toko` (`id_toko`);

--
-- Indeks untuk tabel `nota`
--
ALTER TABLE `nota`
  ADD PRIMARY KEY (`id_nota`),
  ADD UNIQUE KEY `uq_nota_toko_nomor` (`id_toko`,`nomor_nota`);

--
-- Indeks untuk tabel `pengaturan`
--
ALTER TABLE `pengaturan`
  ADD PRIMARY KEY (`id_pengaturan`),
  ADD UNIQUE KEY `id_toko` (`id_toko`);

--
-- Indeks untuk tabel `toko`
--
ALTER TABLE `toko`
  ADD PRIMARY KEY (`id_toko`),
  ADD UNIQUE KEY `no_whatsapp` (`no_whatsapp`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `barang`
--
ALTER TABLE `barang`
  MODIFY `id_barang` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `detail_nota`
--
ALTER TABLE `detail_nota`
  MODIFY `id_detail` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=27;

--
-- AUTO_INCREMENT untuk tabel `kategori`
--
ALTER TABLE `kategori`
  MODIFY `id_kategori` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `nota`
--
ALTER TABLE `nota`
  MODIFY `id_nota` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT untuk tabel `pengaturan`
--
ALTER TABLE `pengaturan`
  MODIFY `id_pengaturan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `toko`
--
ALTER TABLE `toko`
  MODIFY `id_toko` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `barang`
--
ALTER TABLE `barang`
  ADD CONSTRAINT `fk_barang_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori` (`id_kategori`) ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `detail_nota`
--
ALTER TABLE `detail_nota`
  ADD CONSTRAINT `fk_detail_barang` FOREIGN KEY (`id_barang`) REFERENCES `barang` (`id_barang`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_detail_nota` FOREIGN KEY (`id_nota`) REFERENCES `nota` (`id_nota`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `kategori`
--
ALTER TABLE `kategori`
  ADD CONSTRAINT `fk_kategori_toko` FOREIGN KEY (`id_toko`) REFERENCES `toko` (`id_toko`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `nota`
--
ALTER TABLE `nota`
  ADD CONSTRAINT `fk_nota_toko` FOREIGN KEY (`id_toko`) REFERENCES `toko` (`id_toko`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `pengaturan`
--
ALTER TABLE `pengaturan`
  ADD CONSTRAINT `fk_pengaturan_toko` FOREIGN KEY (`id_toko`) REFERENCES `toko` (`id_toko`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
