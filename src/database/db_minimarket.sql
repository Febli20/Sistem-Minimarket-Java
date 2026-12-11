
CREATE DATABASE IF NOT EXISTS db_minimarket;

USE db_minimarket;

-- Tabel barang
CREATE TABLE barang (
    id_barang VARCHAR(10) PRIMARY KEY,
    nama_barang VARCHAR(100) NOT NULL,
    harga DECIMAL(10,2) NOT NULL,
    stok INT NOT NULL
);

-- Tabel transaksi
CREATE TABLE transaksi (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    kode_transaksi VARCHAR(50) UNIQUE,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2),
    diskon DECIMAL(10,2),
    total_bayar DECIMAL(10,2),
    metode_pembayaran VARCHAR(20),
    status_member VARCHAR(20)
);

-- Tabel detail transaksi
CREATE TABLE detail_transaksi (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT,
    id_barang VARCHAR(10),
    jumlah INT,
    harga DECIMAL(10,2),
    subtotal DECIMAL(10,2),

    FOREIGN KEY (id_transaksi)
    REFERENCES transaksi(id_transaksi),

    FOREIGN KEY (id_barang)
    REFERENCES barang(id_barang)
);
