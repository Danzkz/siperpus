package perpus;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import perpus.dao.AnggotaDao;
import perpus.dao.KoleksiDao;
import perpus.dao.LaporanDao;
import perpus.dao.PetugasDao;
import perpus.model.Anggota;
import perpus.model.Buku;
import perpus.model.DetailPeminjaman;
import perpus.model.Koleksi;
import perpus.model.Mahasiswa;
import perpus.model.Peminjaman;
import perpus.model.Petugas;
import perpus.service.PeminjamanService;
import perpus.util.Koneksi;

/**
 * Uji black-box otomatis SIPerpus (Q2).
 *
 * Tiap kasus memberi input lalu membandingkan hasil dengan yang diharapkan,
 * tanpa melihat isi kode. Sebelum tiap kasus database di-reset dari
 * database/siperpus.sql, jadi SEMUA DATA di database siperpus akan ditimpa.
 *
 * Jalankan dari folder proyek (MySQL harus hidup):
 *   mvn compile exec:java -Dexec.mainClass=perpus.UjiBlackBox
 */
public class UjiBlackBox {

    interface Kasus { String jalankan() throws Exception; }
    interface Aksi { void jalankan() throws Exception; }

    static class Gagal extends RuntimeException {
        Gagal(String pesan) { super(pesan); }
    }

    private static final AnggotaDao anggotaDao = new AnggotaDao();
    private static final KoleksiDao koleksiDao = new KoleksiDao();
    private static final PetugasDao petugasDao = new PetugasDao();
    private static final LaporanDao laporanDao = new LaporanDao();
    private static final PeminjamanService service = new PeminjamanService();

    private static final List<String> baris = new ArrayList<>();
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        uji(1, "Anggota", "Simpan data valid",
                "Data tersimpan dan tampil di tabel", () -> {
            Anggota a = new Mahasiswa(0, "Eka Putri", "081234599999", "202553099", "Sistem Informasi");
            anggotaDao.simpan(a);
            List<Anggota> hasil = anggotaDao.cari("Eka");
            cek(hasil.size() == 1, "Data tidak ditemukan setelah disimpan");
            cek(a.getId() > 0, "ID tidak dibuat oleh database");
            return "Tersimpan dengan id " + a.getId() + ", muncul saat dicari 'Eka'";
        });

        uji(2, "Anggota", "Simpan dengan nama kosong",
                "Ditolak: \"Nama tidak boleh kosong.\"", () ->
            tolak("Nama tidak boleh kosong.", () ->
                anggotaDao.simpan(new Mahasiswa(0, "", "081234599999", "202553099", "Sistem Informasi"))));

        uji(3, "Anggota", "Simpan NIM duplikat (202553001)",
                "Ditolak: \"No induk sudah terdaftar\"", () ->
            tolak("No induk sudah terdaftar", () ->
                anggotaDao.simpan(new Mahasiswa(0, "Orang Lain", "081234599998", "202553001", "Sistem Informasi"))));

        uji(4, "Koleksi", "Simpan stok negatif (B099, -5)",
                "Ditolak: \"Stok tidak boleh negatif.\"", () ->
            tolak("Stok tidak boleh negatif.", () ->
                koleksiDao.simpan(new Buku("B099", "Buku Uji", "Penulis Uji", -5))));

        uji(5, "Koleksi", "Pencarian kata kunci \"java\"",
                "Hanya B001 Pemrograman Java Dasar", () -> {
            List<Koleksi> hasil = koleksiDao.cari("java");
            cek(hasil.size() == 1, "Jumlah hasil " + hasil.size() + ", seharusnya 1");
            cek("B001".equals(hasil.get(0).getKode()), "Hasil pertama bukan B001");
            return "1 hasil: " + hasil.get(0);
        });

        uji(6, "Transaksi", "Pinjam valid (Citra Lestari, B001 x2)",
                "Nomor PJM-20261220-001; stok B001 turun 2; jatuh tempo 7 hari", () -> {
            int stokAwal = stok("B001");
            Peminjaman p = buatPinjam(3, "B001", 2, LocalDate.of(2026, 12, 20));
            service.pinjam(p);
            cek("PJM-20261220-001".equals(p.getNo()), "Nomor transaksi " + p.getNo());
            cek(stok("B001") == stokAwal - 2, "Stok B001 = " + stok("B001"));
            cek(p.getJatuhTempo().equals(LocalDate.of(2026, 12, 27)), "Jatuh tempo " + p.getJatuhTempo());
            return "Tersimpan " + p.getNo() + "; stok B001 " + stokAwal + " -> " + stok("B001")
                    + "; jatuh tempo " + p.getJatuhTempo();
        });

        uji(7, "Transaksi", "Melebihi batas pinjam (Budi Santoso sudah pinjam 2, tambah B001 x2)",
                "Ditolak \"Batas pinjam terlampaui\"; tidak ada data baru (rollback)", () -> {
            int pjm = hitung("SELECT COUNT(*) FROM peminjaman");
            int det = hitung("SELECT COUNT(*) FROM detail_peminjaman");
            int stokB001 = stok("B001");
            String pesan = tolak("Batas pinjam terlampaui", () ->
                    service.pinjam(buatPinjam(2, "B001", 2, LocalDate.of(2026, 12, 20))));
            cek(hitung("SELECT COUNT(*) FROM peminjaman") == pjm, "Jumlah peminjaman berubah");
            cek(hitung("SELECT COUNT(*) FROM detail_peminjaman") == det, "Jumlah detail berubah");
            cek(stok("B001") == stokB001, "Stok B001 berubah");
            return pesan + " | tabel dan stok tidak berubah";
        });

        uji(8, "Transaksi", "Stok tidak cukup (Siti Rahmawati, B005 x1 dan S002 x2, stok S002 = 1)",
                "Ditolak \"Stok tidak cukup\"; header, detail, dan stok B005 tidak berubah", () -> {
            int pjm = hitung("SELECT COUNT(*) FROM peminjaman");
            int det = hitung("SELECT COUNT(*) FROM detail_peminjaman");
            int stokB005 = stok("B005");
            int stokS002 = stok("S002");
            Peminjaman p = buatPinjam(6, "B005", 1, LocalDate.of(2026, 12, 20));
            p.tambahDetail(new DetailPeminjaman(koleksiDao.cariByKode("S002"), 2));
            String pesan = tolak("Stok tidak cukup", () -> service.pinjam(p));
            cek(hitung("SELECT COUNT(*) FROM peminjaman") == pjm, "Jumlah peminjaman berubah");
            cek(hitung("SELECT COUNT(*) FROM detail_peminjaman") == det, "Jumlah detail berubah");
            cek(stok("B005") == stokB005, "Stok B005 berubah (rollback gagal)");
            cek(stok("S002") == stokS002, "Stok S002 berubah");
            return pesan + " | rollback berhasil, stok B005 tetap " + stokB005;
        });

        uji(9, "Pengembalian", "Kembali terlambat 3 hari (PJM-20261205-001, kembali 2026-12-22)",
                "Denda Rp9.000; stok bertambah; status KEMBALI", () -> {
            int b002 = stok("B002");
            int b003 = stok("B003");
            Peminjaman p = service.kembalikan("PJM-20261205-001", LocalDate.of(2026, 12, 22));
            cek(p.getTotalDenda() == 9000, "Denda " + p.getTotalDenda() + ", seharusnya 9000");
            cek(stok("B002") == b002 + 2, "Stok B002 = " + stok("B002"));
            cek(stok("B003") == b003 + 1, "Stok B003 = " + stok("B003"));
            String status = teks("SELECT status FROM peminjaman WHERE no_peminjaman='PJM-20261205-001'");
            cek("KEMBALI".equals(status), "Status di database " + status);
            return "Denda Rp" + p.getTotalDenda() + "; stok B002 " + b002 + "->" + stok("B002")
                    + ", B003 " + b003 + "->" + stok("B003") + "; status " + status;
        });

        // Kasus 10: validasi tanggal ada di form LaporanForm (GUI), jadi diuji manual.
        baris.add(String.format("%-3s | %-12s | %-45s | %-8s | %s", 10, "Laporan",
                "Rekap tanggal terbalik (2026-12-31 s.d. 2026-12-01)", "MANUAL",
                "Uji lewat GUI: menu Laporan > L2. Harapan: \"Tanggal akhir tidak boleh sebelum tanggal awal.\""));

        // Kasus tambahan: query laporan.
        uji(11, "Laporan", "L1 bukti peminjaman PJM-20261201-001",
                "2 baris, denda Rp2.000 dan Rp6.000", () -> {
            List<Object[]> data = laporanDao.buktiPeminjaman("PJM-20261201-001");
            cek(data.size() == 2, "Jumlah baris " + data.size());
            long total = 0;
            for (Object[] r : data) {
                total += (Long) r[10];
            }
            cek(total == 8000, "Total denda " + total);
            return data.size() + " baris, total denda Rp" + total;
        });

        uji(12, "Laporan", "L2 rekap periode 2026-12-01 s.d. 2026-12-31",
                "3 anggota, total denda Rp8.000", () -> {
            List<Object[]> data = laporanDao.rekapPerPeriode(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
            cek(data.size() == 3, "Jumlah anggota " + data.size());
            long total = 0;
            for (Object[] r : data) {
                total += (Long) r[5];
            }
            cek(total == 8000, "Total denda " + total);
            return data.size() + " anggota, total denda Rp" + total;
        });

        System.out.println();
        System.out.println("No  | Fitur        | Skenario                                      | Status   | Hasil aktual / catatan");
        System.out.println("----+--------------+-----------------------------------------------+----------+------------------------");
        baris.forEach(System.out::println);
        System.out.println();
        System.out.println("LULUS: " + lulus + " | GAGAL: " + gagal + " | Kasus 10 diuji manual lewat GUI");

        Path keluaran = Path.of("laporan", "hasil_uji_blackbox.txt");
        Files.createDirectories(keluaran.getParent());
        Files.write(keluaran, baris);
        System.out.println("Hasil disimpan ke " + keluaran);
    }

    // ------------------------------------------------------------------ pembantu

    private static void uji(int no, String fitur, String skenario, String harapan, Kasus kasus) {
        String status;
        String aktual;
        try {
            resetDb();
            aktual = kasus.jalankan();
            status = "LULUS";
            lulus++;
        } catch (Gagal g) {
            status = "GAGAL";
            aktual = g.getMessage();
            gagal++;
        } catch (Exception e) {
            status = "GAGAL";
            aktual = "Error tak terduga: " + e;
            gagal++;
        }
        baris.add(String.format("%-3d | %-12s | %-45s | %-8s | %s", no, fitur, potong(skenario, 45), status, aktual));
    }

    /** Aksi HARUS ditolak dengan exception yang pesannya memuat potongan tertentu. */
    private static String tolak(String potonganPesan, Aksi aksi) throws Exception {
        try {
            aksi.jalankan();
        } catch (IllegalArgumentException | IllegalStateException e) {
            if (e.getMessage() == null || !e.getMessage().contains(potonganPesan)) {
                throw new Gagal("Ditolak tetapi pesan berbeda: " + e.getMessage());
            }
            return "Ditolak: " + e.getMessage();
        }
        throw new Gagal("Seharusnya ditolak, tetapi diterima");
    }

    private static void cek(boolean kondisi, String pesanGagal) {
        if (!kondisi) {
            throw new Gagal(pesanGagal);
        }
    }

    private static Peminjaman buatPinjam(int idAnggota, String kode, int jumlah, LocalDate tanggal) throws SQLException {
        Anggota anggota = anggotaDao.cariById(idAnggota);
        Petugas petugas = petugasDao.login("admin", "admin123");
        Peminjaman p = new Peminjaman(null, tanggal, anggota, petugas);
        p.tambahDetail(new DetailPeminjaman(koleksiDao.cariByKode(kode), jumlah));
        return p;
    }

    private static int stok(String kode) throws SQLException {
        return hitung("SELECT stok FROM koleksi WHERE kode='" + kode + "'");
    }

    private static int hitung(String sql) throws SQLException {
        try (Connection c = Koneksi.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static String teks(String sql) throws SQLException {
        try (Connection c = Koneksi.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    private static String potong(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    /** Mencari siperpus.sql di beberapa lokasi umum supaya tidak bergantung folder kerja. */
    private static Path cariSql() {
        String[] kandidat = {"database/siperpus.sql", "siperpus/database/siperpus.sql", "../database/siperpus.sql"};
        for (String k : kandidat) {
            Path p = Path.of(k);
            if (Files.exists(p)) {
                return p;
            }
        }
        throw new IllegalStateException("siperpus.sql tidak ditemukan. Folder kerja saat ini: "
                + Path.of("").toAbsolutePath() + " (buka folder siperpus yang berisi folder 'database')");
    }

    /** Mengembalikan database ke data contoh awal (isi database/siperpus.sql). */
    private static void resetDb() throws Exception {
        StringBuilder sql = new StringBuilder();
        for (String b : Files.readString(cariSql()).split("\n")) {
            int i = b.indexOf("--");
            sql.append(i >= 0 ? b.substring(0, i) : b).append('\n');
        }
        try (Connection c = Koneksi.getConnection(); Statement st = c.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS=0");
            for (String t : new String[] {"detail_peminjaman", "peminjaman", "koleksi", "anggota", "petugas"}) {
                st.execute("DROP TABLE IF EXISTS " + t);
            }
            st.execute("SET FOREIGN_KEY_CHECKS=1");
            for (String perintah : sql.toString().split(";")) {
                String s = perintah.trim();
                String u = s.toUpperCase();
                if (s.isEmpty() || u.startsWith("DROP DATABASE") || u.startsWith("CREATE DATABASE")
                        || u.startsWith("USE ")) {
                    continue;
                }
                st.execute(s);
            }
        }
    }
}