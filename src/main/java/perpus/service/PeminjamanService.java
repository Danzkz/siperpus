package perpus.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import perpus.dao.KoleksiDao;
import perpus.dao.PeminjamanDao;
import perpus.model.DetailPeminjaman;
import perpus.model.Peminjaman;
import perpus.util.Koneksi;

/** Aturan bisnis dan transaksi JDBC (D4): header + detail + stok disimpan atomik. */
public class PeminjamanService {

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();

    /** Menyimpan peminjaman baru: cek batas pinjam & stok, simpan, kurangi stok. */
    public void pinjam(Peminjaman p) throws SQLException {
        if (p.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu koleksi yang akan dipinjam.");
        }
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                int aktif = peminjamanDao.jumlahAktif(c, p.getAnggota().getId());
                int batas = p.getAnggota().getBatasPinjam();          // dynamic binding
                if (aktif + p.getTotalJumlah() > batas) {
                    throw new IllegalArgumentException("Batas pinjam terlampaui. Batas " + batas
                            + " koleksi, sedang dipinjam " + aktif + ", diminta " + p.getTotalJumlah() + ".");
                }
                p.setNo(peminjamanDao.nomorBerikut(c, p.getTanggal()));
                peminjamanDao.simpan(c, p);
                for (DetailPeminjaman d : p.getDetails()) {
                    if (!koleksiDao.ubahStok(c, d.getKoleksi().getKode(), -d.getJumlah())) {
                        throw new IllegalArgumentException("Stok tidak cukup untuk: " + d.getKoleksi().getNama());
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();      // semua perubahan dibatalkan bila ada yang gagal
                throw e;
            }
        }
    }

    /** Memproses pengembalian: hitung denda polimorfis, simpan, tambah stok. */
    public Peminjaman kembalikan(String no, LocalDate tglKembali) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Peminjaman p = peminjamanDao.cariByNo(c, no);
                if (p == null) {
                    throw new IllegalArgumentException("Transaksi tidak ditemukan: " + no);
                }
                if ("KEMBALI".equals(p.getStatus())) {
                    throw new IllegalStateException("Transaksi " + no + " sudah dikembalikan.");
                }
                if (tglKembali.isBefore(p.getTanggal())) {
                    throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
                }
                p.hitungDenda(tglKembali);
                peminjamanDao.tandaiKembali(c, p);
                for (DetailPeminjaman d : p.getDetails()) {
                    koleksiDao.ubahStok(c, d.getKoleksi().getKode(), d.getJumlah());
                }
                p.setStatus("KEMBALI");
                c.commit();
                return p;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
