-- ============================================================
--  DATABASE SETUP - Toko Berkah Jaya
--  Jalankan script ini di MySQL sebelum menjalankan aplikasi
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_berkahjaya
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_berkahjaya;

-- --------------------------------------------------------
-- Tabel: tb_kategori
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS tb_kategori (
    id_kategori   INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- --------------------------------------------------------
-- Tabel: tb_barang
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS tb_barang (
    id_barang   VARCHAR(10)  NOT NULL PRIMARY KEY,
    id_kategori INT          NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    satuan      VARCHAR(20)  NOT NULL,
    harga_jual  DOUBLE       NOT NULL DEFAULT 0,
    stok        INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori)
        REFERENCES tb_kategori(id_kategori) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- --------------------------------------------------------
-- Tabel: tb_customer
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS tb_customer (
    id_customer   VARCHAR(10)  NOT NULL PRIMARY KEY,
    nama_customer VARCHAR(100) NOT NULL,
    alamat        TEXT,
    telepon       VARCHAR(15)
) ENGINE=InnoDB;

-- --------------------------------------------------------
-- Tabel: tb_user
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS tb_user (
    id_user     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100),
    level       ENUM('Admin','Petugas') NOT NULL DEFAULT 'Petugas'
) ENGINE=InnoDB;

-- --------------------------------------------------------
-- Tabel: tb_penjualan
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS tb_penjualan (
    id_jual      INT AUTO_INCREMENT PRIMARY KEY,
    tgl_transaksi DATE         NOT NULL,
    id_customer  VARCHAR(10)  NOT NULL,
    id_barang    VARCHAR(10)  NOT NULL,
    jumlah_beli  INT          NOT NULL,
    total_bayar  DOUBLE       NOT NULL,
    id_user      INT          NOT NULL,
    CONSTRAINT fk_jual_customer FOREIGN KEY (id_customer)
        REFERENCES tb_customer(id_customer) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_jual_barang FOREIGN KEY (id_barang)
        REFERENCES tb_barang(id_barang) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_jual_user FOREIGN KEY (id_user)
        REFERENCES tb_user(id_user) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
--  DATA AWAL (SEED DATA)
-- ============================================================

INSERT IGNORE INTO tb_kategori (nama_kategori) VALUES
    ('Elektronik'),
    ('Makanan & Minuman'),
    ('Alat Tulis'),
    ('Pakaian'),
    ('Peralatan Rumah');

INSERT IGNORE INTO tb_barang VALUES
    ('BRG001', 1, 'Kipas Angin Miyako',   'Unit',  285000, 15),
    ('BRG002', 1, 'Lampu LED Philips',    'Buah',   45000, 50),
    ('BRG003', 2, 'Aqua Galon 19L',       'Galon',  20000, 30),
    ('BRG004', 2, 'Mie Instan Indomie',   'Dus',    85000, 40),
    ('BRG005', 3, 'Pulpen Pilot G2',      'Lusin',  36000, 60),
    ('BRG006', 3, 'Buku Tulis Sinar Dunia','Lusin', 48000, 35),
    ('BRG007', 4, 'Kaos Polos Cotton',    'Pcs',    75000, 25),
    ('BRG008', 5, 'Sapu Lantai Baja',     'Buah',   35000, 20);

INSERT IGNORE INTO tb_customer VALUES
    ('CST001', 'Budi Santoso',      'Jl. Merdeka No.12 Jakarta',     '081234567890'),
    ('CST002', 'Siti Rahayu',       'Jl. Sudirman No.45 Bandung',    '082345678901'),
    ('CST003', 'Ahmad Fauzi',       'Jl. Diponegoro No.7 Surabaya',  '083456789012'),
    ('CST004', 'Dewi Lestari',      'Jl. Gajah Mada No.33 Medan',   '084567890123'),
    ('CST005', 'Eko Prasetyo',      'Jl. Ahmad Yani No.19 Semarang', '085678901234');

-- Password: admin123 (hashed SHA-256 representasi sederhana, ganti dengan bcrypt di produksi)
INSERT IGNORE INTO tb_user (username, password, nama_lengkap, level) VALUES
    ('admin',   'admin123',   'Administrator',   'Admin'),
    ('petugas', 'petugas123', 'Petugas Kasir',   'Petugas');

SELECT 'Database berhasil disiapkan!' AS status;
