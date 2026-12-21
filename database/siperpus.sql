-- =====================================================================
-- SIPerpus - Sistem Informasi Peminjaman Perpustakaan Prodi
-- Script MySQL 8 (InnoDB): DDL 5 tabel + data contoh
-- Jalankan:  mysql -u root < database/siperpus.sql
-- Login aplikasi: username admin / password admin123
-- =====================================================================
DROP DATABASE IF EXISTS siperpus;
CREATE DATABASE siperpus CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siperpus;

CREATE TABLE petugas (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(30)  NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL,            -- SHA-256 (hex)
    nama      VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE anggota (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    jenis       ENUM('MAHASISWA','DOSEN') NOT NULL,
    no_induk    VARCHAR(20)  NOT NULL UNIQUE,   -- NIM (mahasiswa) / NIDN (dosen)
    nama        VARCHAR(100) NOT NULL,
    no_hp       VARCHAR(15)  NOT NULL,
    prodi_unit  VARCHAR(100) NOT NULL           -- prodi (mahasiswa) / unit (dosen)
) ENGINE=InnoDB;

CREATE TABLE koleksi (
    kode     VARCHAR(15)  PRIMARY KEY,
    jenis    ENUM('BUKU','SKRIPSI') NOT NULL,
    nama     VARCHAR(150) NOT NULL,
    penulis  VARCHAR(100) NOT NULL,
    stok     INT NOT NULL,
    CONSTRAINT chk_stok CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
    no_peminjaman  VARCHAR(25) PRIMARY KEY,
    tanggal        DATE NOT NULL,
    jatuh_tempo    DATE NOT NULL,
    id_anggota     INT  NOT NULL,
    id_petugas     INT  NOT NULL,
    status         ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
    CONSTRAINT fk_pinjam_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id),
    CONSTRAINT fk_pinjam_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    no_peminjaman  VARCHAR(25) NOT NULL,
    kode_koleksi   VARCHAR(15) NOT NULL,
    jumlah         INT    NOT NULL,
    tgl_kembali    DATE   NULL,
    denda          BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_jumlah CHECK (jumlah > 0),
    CONSTRAINT fk_detail_pinjam  FOREIGN KEY (no_peminjaman) REFERENCES peminjaman(no_peminjaman) ON DELETE CASCADE,
    CONSTRAINT fk_detail_koleksi FOREIGN KEY (kode_koleksi)  REFERENCES koleksi(kode)
) ENGINE=InnoDB;

-- ---------------------------- DATA CONTOH ----------------------------
INSERT INTO petugas (username, password, nama) VALUES
('admin', SHA2('admin123', 256), 'Petugas Perpustakaan Prodi');

INSERT INTO anggota (jenis, no_induk, nama, no_hp, prodi_unit) VALUES
('MAHASISWA', '202553001', 'Andi Saputra',        '081234500001', 'Sistem Informasi'),
('MAHASISWA', '202553002', 'Budi Santoso',        '081234500002', 'Sistem Informasi'),
('MAHASISWA', '202553003', 'Citra Lestari',       '081234500003', 'Sistem Informasi'),
('MAHASISWA', '202553004', 'Dina Marlina',        '081234500004', 'Sistem Informasi'),
('DOSEN',     '0610018801', 'Dr. Hendra Wijaya',  '081234500005', 'Prodi Sistem Informasi'),
('DOSEN',     '0615058202', 'Siti Rahmawati, M.Kom.', '081234500006', 'Prodi Sistem Informasi');

-- stok sudah memperhitungkan koleksi yang sedang dipinjam (transaksi 2 dan 3)
INSERT INTO koleksi (kode, jenis, nama, penulis, stok) VALUES
('B001', 'BUKU',    'Pemrograman Java Dasar',                 'Budi Raharjo', 5),
('B002', 'BUKU',    'Basis Data dengan MySQL',                'Siti Aminah',  4),
('B003', 'BUKU',    'Analisis dan Perancangan Sistem',        'Joko Susilo',  2),
('B004', 'BUKU',    'Rekayasa Perangkat Lunak',               'Rina Wulandari', 3),
('B005', 'BUKU',    'Jaringan Komputer',                      'Agus Pratama', 5),
('S001', 'SKRIPSI', 'Sistem Informasi Akademik Berbasis Web', 'Ahmad Fauzi',  2),
('S002', 'SKRIPSI', 'Analisis Sentimen Aplikasi Mobile',      'Dewi Lestari', 1),
('S003', 'SKRIPSI', 'Perancangan ERP untuk UMKM',             'Rizki Pratama', 2);

-- Transaksi 1: sudah kembali, terlambat 2 hari (jatuh tempo 08 Des, kembali 10 Des)
INSERT INTO peminjaman VALUES ('PJM-20261201-001', '2026-12-01', '2026-12-08', 1, 1, 'KEMBALI');
INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah, tgl_kembali, denda) VALUES
('PJM-20261201-001', 'B001', 1, '2026-12-10', 2000),
('PJM-20261201-001', 'S001', 1, '2026-12-10', 6000);

-- Transaksi 2: dosen, masih dipinjam (jatuh tempo 19 Des)
INSERT INTO peminjaman VALUES ('PJM-20261205-001', '2026-12-05', '2026-12-19', 5, 1, 'DIPINJAM');
INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah) VALUES
('PJM-20261205-001', 'B002', 2),
('PJM-20261205-001', 'B003', 1);

-- Transaksi 3: mahasiswa, masih dipinjam (jatuh tempo 25 Des)
INSERT INTO peminjaman VALUES ('PJM-20261218-001', '2026-12-18', '2026-12-25', 2, 1, 'DIPINJAM');
INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah) VALUES
('PJM-20261218-001', 'B004', 1),
('PJM-20261218-001', 'S002', 1);
