-- ============================================================
--  DATABASE PENJUALAN
--  Skripsi BNSP Junior Programmer
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_penjualan
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_penjualan;

-- ------------------------------------------------------------
--  tabel konsumen
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS konsumen (
    id INT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20),
    alamat VARCHAR(200),
    email VARCHAR(100),
    PRIMARY KEY (id)
);

-- ------------------------------------------------------------
--  tabel distriutor
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS distributor (
    id INT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20),
    alamat VARCHAR(200),
    email VARCHAR(100),
    PRIMARY KEY (id)
);

-- ------------------------------------------------------------
--  tabel barang
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS barang (
    id INT NOT NULL AUTO_INCREMENT,
    kode_barang VARCHAR(20) NOT NULL,
    nama_barang VARCHAR(150) NOT NULL,
    harga_beli DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    harga_jual DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    stok INT NOT NULL DEFAULT 0,
    id_distributor INT,
    PRIMARY KEY (id),
    UNIQUE KEY uq_kode_barang (kode_barang),
    CONSTRAINT fk_barang_distributor
        FOREIGN KEY (id_distributor)
        REFERENCES distributor(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- ------------------------------------------------------------
--  tabel transaksi penjualan
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS transaksi_penjualan (
    id INT NOT NULL AUTO_INCREMENT,
    nomor_transaksi VARCHAR(30) NOT NULL,
    tanggal DATE NOT NULL,
    id_konsumen INT,
    total_harga DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    keterangan TEXT,
    PRIMARY KEY (id),
    UNIQUE KEY uq_nomor_transaksi (nomor_transaksi),
    CONSTRAINT fk_transaksi_konsumen
        FOREIGN KEY (id_konsumen)
        REFERENCES konsumen(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- ------------------------------------------------------------
--  data untuk detail transaksi antara transaksi_penjualan dan barang
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS detail_transaksi (
    id INT NOT NULL AUTO_INCREMENT,
    id_transaksi INT NOT NULL,
    id_barang INT NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DECIMAL(15,2) NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_detail_transaksi
        FOREIGN KEY (id_transaksi)
        REFERENCES transaksi_penjualan(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_detail_barang
        FOREIGN KEY (id_barang)
        REFERENCES barang(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- ------------------------------------------------------------
--  data buat testing di table
-- ------------------------------------------------------------
INSERT INTO distributor (nama, telepon, alamat, email) VALUES
('PT Sumber Jaya', '021-1234567', 'Jl. Raya No.1, Jakarta', 'sumberjaya@example.com'),
('CV Maju Bersama','022-7654321', 'Jl. Merdeka No.5, Bandung','majubersama@example.com');

INSERT INTO konsumen (nama, telepon, alamat, email) VALUES
('Budi Santoso','081234567890', 'Jl. Sudirman No.10, Jakarta', 'budi@mail.com'),
('Siti Rahayu','082345678901', 'Jl. Gatot Subroto No.3, Jakarta', 'siti@mail.com');

INSERT INTO barang (kode_barang, nama_barang, harga_beli, harga_jual, stok, id_distributor) VALUES
('BRG-001', 'Pensil 2B', 2000.00,  3500.00, 100, 1),
('BRG-002', 'Buku Tulis A5', 4000.00,  6500.00,  50, 1),
('BRG-003', 'Pulpen Hitam', 3000.00,  5000.00,  80, 2);
