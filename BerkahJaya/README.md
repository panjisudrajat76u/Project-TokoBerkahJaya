# 🏪 Sistem Manajemen Penjualan — Toko Berkah Jaya

Aplikasi desktop berbasis **Java Swing** dengan koneksi **MySQL** untuk manajemen data barang, customer, dan transaksi penjualan.

---

## 📋 Fitur Utama

| Modul | Fitur |
|---|---|
| **Dashboard** | Ringkasan stok, customer, transaksi, dan total pendapatan |
| **Data Barang** | CRUD lengkap: tambah, ubah, hapus, cari produk |
| **Data Customer** | CRUD lengkap: tambah, ubah, hapus, cari pelanggan |
| **Transaksi** | Form penjualan dengan harga otomatis, validasi stok, pengurangan stok atomik |
| **Laporan** | Riwayat transaksi, filter tanggal, total pendapatan, export CSV |

---

## 🗄️ Arsitektur Database

```
db_berkahjaya
├── tb_kategori   (id_kategori, nama_kategori)
├── tb_barang     (id_barang PK, id_kategori FK, nama_barang, satuan, harga_jual, stok)
├── tb_customer   (id_customer PK, nama_customer, alamat, telepon)
├── tb_user       (id_user PK, username, password, nama_lengkap, level)
└── tb_penjualan  (id_jual PK, tgl_transaksi, id_customer FK, id_barang FK, jumlah_beli, total_bayar, id_user FK)
```

---

## 📁 Struktur Project

```
BerkahJaya/
├── src/
│   └── berkahjaya/
│       ├── Main.java                  ← Entry point
│       ├── model/
│       │   ├── Barang.java
│       │   ├── Customer.java
│       │   ├── Kategori.java
│       │   ├── Penjualan.java
│       │   └── User.java
│       ├── dao/
│       │   ├── BarangDAO.java
│       │   ├── CustomerDAO.java
│       │   ├── KategoriDAO.java
│       │   ├── PenjualanDAO.java      ← Logika transaksi atomik
│       │   └── UserDAO.java
│       ├── ui/
│       │   ├── LoginForm.java
│       │   ├── MainFrame.java
│       │   ├── DashboardPanel.java
│       │   ├── BarangPanel.java
│       │   ├── CustomerPanel.java
│       │   ├── TransaksiPanel.java    ← JComboBox + ActionListener + validasi stok
│       │   └── LaporanPanel.java
│       └── util/
│           ├── DBConnection.java
│           └── UIHelper.java
├── lib/
│   └── mysql-connector-j-x.x.x.jar   ← Download & letakkan di sini
├── database_setup.sql                 ← Jalankan ini di MySQL dulu!
├── build_run.bat                      ← Windows
├── build_run.sh                       ← Linux/Mac
└── README.md
```

---

## ⚙️ Cara Setup & Menjalankan

### Prasyarat
- Java JDK 11 atau lebih baru
- MySQL Server 8.0+
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (download JAR-nya)

### Langkah 1 — Setup Database
```sql
-- Di MySQL Workbench / phpMyAdmin / terminal MySQL:
SOURCE /path/to/database_setup.sql;
```

### Langkah 2 — Konfigurasi Koneksi
Edit file `src/berkahjaya/util/DBConnection.java`:
```java
private static final String HOST     = "localhost";   // sesuaikan
private static final String PORT     = "3306";        // sesuaikan
private static final String DATABASE = "db_berkahjaya";
private static final String USER     = "root";        // username MySQL
private static final String PASSWORD = "";            // password MySQL
```

### Langkah 3 — Letakkan MySQL Connector JAR
```
Salin file mysql-connector-j-x.x.x.jar ke folder lib/
Ubah nama JAR di build_run.bat / build_run.sh sesuai versi
```

### Langkah 4 — Compile & Jalankan
```bash
# Windows:
build_run.bat

# Linux/Mac:
chmod +x build_run.sh
./build_run.sh
```

### Langkah 5 — Login
```
Username : admin
Password : admin123
```

---

## 🔑 Logika Bisnis Penting

### Transaksi (TransaksiPanel.java)

```java
// ActionListener: Harga otomatis saat barang dipilih
cbBarang.addActionListener(e -> {
    Barang b = (Barang) cbBarang.getSelectedItem();
    tfHarga.setText(UIHelper.formatRupiah(b.getHargaJual()));
    tfStok.setText(String.valueOf(b.getStok()));
    hitungTotal();
});

// Validasi stok sebelum simpan
if (jumlah > selectedBarang.getStok()) {
    JOptionPane.showMessageDialog(...); // tampilkan peringatan
    return;
}
```

### Pengurangan Stok Atomik (PenjualanDAO.java)

```java
// 1. Cek stok dengan row-level lock
SELECT stok FROM tb_barang WHERE id_barang = ? FOR UPDATE

// 2. Insert transaksi
INSERT INTO tb_penjualan(tgl_transaksi, id_customer, id_barang, jumlah_beli, total_bayar, id_user)
VALUES (?, ?, ?, ?, ?, ?)

// 3. Kurangi stok otomatis
UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?

// Jika salah satu gagal → ROLLBACK (data tetap konsisten)
```

---

## 👤 Default Users

| Username | Password   | Level   |
|----------|-----------|---------|
| admin    | admin123  | Admin   |
| petugas  | petugas123| Petugas |

---

## 📌 Catatan Pengembangan

- **Pola Desain**: DAO Pattern (Data Access Object) — memisahkan logika bisnis dari UI
- **Thread Safety**: Semua operasi DB dibungkus dalam `try-with-resources`
- **Transaksi Atomik**: INSERT + UPDATE stok dalam satu database transaction dengan ROLLBACK jika gagal
- **Validasi Berlapis**: Validasi di UI (form) + validasi di DB (FOR UPDATE lock)
