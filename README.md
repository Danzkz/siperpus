# SIPerpus - Sistem Informasi Peminjaman Perpustakaan Prodi

UAS Praktek Pemrograman Berorientasi Obyek (SOB213) - varian digit akhir NIM 2: Perpustakaan prodi.
Java 17+ - MySQL 8 (InnoDB) - JDBC (`mysql-connector-j`, tanpa ORM) - GUI Java Swing.

## Cara menjalankan

1. Pasang JDK 17 atau lebih baru, MySQL 8, dan Maven. Di VS Code pasang *Extension Pack for Java*.
2. Pastikan MySQL berjalan, lalu impor database (membuat database `siperpus` beserta data contoh):

       mysql -u root < database/siperpus.sql

   Bila root memakai password: `mysql -u root -p < database/siperpus.sql`.
3. Cek konfigurasi koneksi di `src/main/resources/db.properties`
   (bawaan: user `root`, password kosong, database `siperpus`).
4. Jalankan aplikasi dari folder proyek:

       mvn compile exec:java

   atau buka folder ini di VS Code lalu jalankan class `perpus.Main`.
5. Login: **admin** / **admin123**.

Demo polymorphism di konsol (tanpa database): jalankan class `perpus.DemoPolimorfisme`.

## Struktur package

| Package | Isi |
|---|---|
| `perpus.model` | Anggota (abstract), Mahasiswa, Dosen, Koleksi (abstract), Buku, Skripsi, Petugas, Peminjaman, DetailPeminjaman |
| `perpus.dao` | `Dao<T>`, AnggotaDao, KoleksiDao, PetugasDao, PeminjamanDao, LaporanDao |
| `perpus.service` | PeminjamanService (aturan bisnis + transaksi commit/rollback) |
| `perpus.view` | LoginForm, MenuUtama, AnggotaForm, KoleksiForm, TransaksiForm, LaporanForm, PratinjauLaporan |
| `perpus.util` | Koneksi, Hash, Sesi, Pesan, TabelUtil |

## Aturan bisnis (lewat overriding)

| Class | Batas pinjam | Lama pinjam | Denda per unit per hari |
|---|---|---|---|
| Mahasiswa | 3 koleksi | 7 hari | - |
| Dosen | 5 koleksi | 14 hari | - |
| Buku | - | - | Rp1.000 |
| Skripsi | - | - | Rp3.000 |

## Laporan

Menu **Laporan**: L1 (bukti peminjaman per nomor transaksi) dan L2 (rekap per periode).
Tombol **Cetak / Simpan PDF** membuka dialog cetak; pilih *Microsoft Print to PDF* atau *Save as PDF*
untuk menghasilkan file PDF.

## Dokumen

`docs/class_diagram.png` dan `docs/erd.png`.

## Uji black-box otomatis

Jalankan dari folder proyek (MySQL harus hidup; database akan di-reset dari `database/siperpus.sql`):

    mvn compile exec:java -Dexec.mainClass=perpus.UjiBlackBox

Hasil tampil di konsol dan disimpan di `laporan/hasil_uji_blackbox.txt`. Kasus 10 (tanggal terbalik) diuji manual lewat menu Laporan.


## Peta file per target harian

Seluruh draf kode (disusun dengan bantuan asisten AI) masuk sekaligus pada commit awal `827cf8f`. Tabel ini menunjukkan file untuk tiap target, bukan urutan pengerjaan.

| Target | File utama | Masuk di commit |
|---|---|---|
| Hari 1: setup, Class Diagram, ERD, class model | `pom.xml`, `docs/`, `src/main/java/perpus/model/` | `cbf9779` |
| Hari 2: SQL, koneksi, Dao, login, menu, Anggota | `database/siperpus.sql`, `util/Koneksi`, `dao/Dao`, `dao/PetugasDao`, `dao/AnggotaDao`, `view/LoginForm`, `view/MenuUtama`, `view/AnggotaForm` | `f93fdf1` |
| Hari 3: Koleksi, validasi, pencarian | `dao/KoleksiDao`, `view/KoleksiForm` | `1b70a9b` |
| Hari 4: transaksi, denda, commit/rollback | `dao/PeminjamanDao`, `service/PeminjamanService`, `view/TransaksiForm` | `4fa4aac` |
| Hari 5: laporan dan uji | `dao/LaporanDao`, `view/LaporanForm`, `view/PratinjauLaporan`, `UjiBlackBox` | `af581da` |
