package perpus.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import perpus.util.Koneksi;

/** Query laporan: JOIN beberapa tabel dan agregasi (L1, L2). */
public class LaporanDao {

    /**
     * L1 - bukti peminjaman per nomor transaksi (JOIN 5 tabel).
     * Kolom: 0 no, 1 tanggal, 2 jatuh tempo, 3 anggota, 4 petugas, 5 kode, 6 judul, 7 jenis,
     * 8 jumlah, 9 tgl kembali, 10 denda.
     */
    public List<Object[]> buktiPeminjaman(String no) throws SQLException {
        String sql = "SELECT p.no_peminjaman, p.tanggal, p.jatuh_tempo, a.nama AS anggota, pt.nama AS petugas, "
                + "k.kode, k.nama AS judul, k.jenis, d.jumlah, d.tgl_kembali, d.denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN petugas pt ON pt.id = p.id_petugas "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "JOIN koleksi k ON k.kode = d.kode_koleksi "
                + "WHERE p.no_peminjaman = ? ORDER BY d.id";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date kembali = rs.getDate("tgl_kembali");
                    hasil.add(new Object[] {rs.getString(1), rs.getDate(2).toLocalDate(),
                        rs.getDate(3).toLocalDate(), rs.getString(4), rs.getString(5), rs.getString(6),
                        rs.getString(7), rs.getString(8), rs.getInt(9),
                        kembali == null ? "-" : kembali.toLocalDate().toString(), rs.getLong(11)});
                }
            }
        }
        return hasil;
    }

    /**
     * L2 - rekap peminjaman per anggota pada rentang tanggal (JOIN 3 tabel + GROUP BY).
     * Kolom: no induk, nama, jenis, jumlah transaksi, jumlah koleksi, total denda.
     */
    public List<Object[]> rekapPerPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.no_induk, a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no_peminjaman) AS jml_transaksi, "
                + "SUM(d.jumlah) AS jml_koleksi, SUM(d.denda) AS total_denda "
                + "FROM anggota a "
                + "JOIN peminjaman p ON p.id_anggota = a.id "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.no_induk, a.nama, a.jenis "
                + "ORDER BY jml_transaksi DESC, a.nama";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[] {rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getLong(4), rs.getLong(5), rs.getLong(6)});
                }
            }
        }
        return hasil;
    }
}
