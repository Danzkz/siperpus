package perpus.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import perpus.model.Anggota;
import perpus.model.DetailPeminjaman;
import perpus.model.Koleksi;
import perpus.model.Peminjaman;
import perpus.model.Petugas;

/**
 * Akses data transaksi. Method yang menerima Connection dipakai oleh
 * PeminjamanService agar semuanya berjalan dalam satu transaksi JDBC.
 */
public class PeminjamanDao {

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PetugasDao petugasDao = new PetugasDao();

    public String nomorBerikut(Connection c, LocalDate tgl) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE tanggal = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tgl));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("PJM-%s-%03d", tgl.format(DateTimeFormatter.BASIC_ISO_DATE), rs.getInt(1) + 1);
            }
        }
    }

    /** Menyimpan header lalu semua detail (dipanggil di dalam transaksi service). */
    public void simpan(Connection c, Peminjaman p) throws SQLException {
        String sqlHeader = "INSERT INTO peminjaman (no_peminjaman, tanggal, jatuh_tempo, id_anggota, id_petugas, status)"
                + " VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlHeader)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setDate(3, Date.valueOf(p.getJatuhTempo()));
            ps.setInt(4, p.getAnggota().getId());
            ps.setInt(5, p.getPetugas().getId());
            ps.setString(6, p.getStatus());
            ps.executeUpdate();
        }
        String sqlDetail = "INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah) VALUES (?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailPeminjaman d : p.getDetails()) {
                ps.setString(1, p.getNo());
                ps.setString(2, d.getKoleksi().getKode());
                ps.setInt(3, d.getJumlah());
                ps.executeUpdate();
            }
        }
    }

    /** Total unit koleksi yang saat ini masih dipinjam oleh seorang anggota. */
    public int jumlahAktif(Connection c, int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM peminjaman p "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.id_anggota = ? AND p.status = 'DIPINJAM'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Memuat peminjaman lengkap (anggota, petugas, detail + koleksi) atau null bila tidak ada. */
    public Peminjaman cariByNo(Connection c, String no) throws SQLException {
        LocalDate tanggal;
        LocalDate jatuhTempo;
        int idAnggota;
        int idPetugas;
        String status;
        String sql = "SELECT tanggal, jatuh_tempo, id_anggota, id_petugas, status "
                + "FROM peminjaman WHERE no_peminjaman = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                tanggal = rs.getDate("tanggal").toLocalDate();
                jatuhTempo = rs.getDate("jatuh_tempo").toLocalDate();
                idAnggota = rs.getInt("id_anggota");
                idPetugas = rs.getInt("id_petugas");
                status = rs.getString("status");
            }
        }
        Anggota anggota = anggotaDao.cariById(c, idAnggota);
        Petugas petugas = petugasDao.cariById(c, idPetugas);
        Peminjaman p = new Peminjaman(no, tanggal, anggota, petugas);
        p.setJatuhTempo(jatuhTempo);
        p.setStatus(status);

        List<Object[]> baris = new ArrayList<>();
        String sqlDetail = "SELECT id, kode_koleksi, jumlah, tgl_kembali, denda "
                + "FROM detail_peminjaman WHERE no_peminjaman = ? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tgl = rs.getDate("tgl_kembali");
                    baris.add(new Object[] {rs.getInt("id"), rs.getString("kode_koleksi"), rs.getInt("jumlah"),
                        tgl == null ? null : tgl.toLocalDate(), rs.getLong("denda")});
                }
            }
        }
        for (Object[] b : baris) {
            Koleksi k = koleksiDao.cariByKode(c, (String) b[1]);
            DetailPeminjaman d = new DetailPeminjaman(k, (Integer) b[2]);
            d.setId((Integer) b[0]);
            d.setTglKembali((LocalDate) b[3]);
            d.setDenda((Long) b[4]);
            p.tambahDetail(d);
        }
        return p;
    }

    /** Menyimpan hasil pengembalian: tgl kembali + denda tiap detail, lalu status header. */
    public void tandaiKembali(Connection c, Peminjaman p) throws SQLException {
        String sqlDetail = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailPeminjaman d : p.getDetails()) {
                ps.setDate(1, Date.valueOf(d.getTglKembali()));
                ps.setLong(2, d.getDenda());
                ps.setInt(3, d.getId());
                ps.executeUpdate();
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE peminjaman SET status = 'KEMBALI' WHERE no_peminjaman = ?")) {
            ps.setString(1, p.getNo());
            ps.executeUpdate();
        }
    }

    /** Daftar transaksi untuk tabel: no, tanggal, jatuh tempo, anggota, status, jumlah unit. */
    public List<Object[]> daftar() throws SQLException {
        return daftar("SEMUA");
    }

    /** Overloading: daftar dengan filter status (SEMUA / DIPINJAM / KEMBALI). */
    public List<Object[]> daftar(String status) throws SQLException {
        String sql = "SELECT p.no_peminjaman, p.tanggal, p.jatuh_tempo, a.nama, p.status, SUM(d.jumlah) AS jml "
                + "FROM peminjaman p JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE (? = 'SEMUA' OR p.status = ?) "
                + "GROUP BY p.no_peminjaman, p.tanggal, p.jatuh_tempo, a.nama, p.status "
                + "ORDER BY p.tanggal DESC, p.no_peminjaman DESC";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = perpus.util.Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[] {rs.getString(1), rs.getDate(2).toLocalDate(),
                        rs.getDate(3).toLocalDate(), rs.getString(4), rs.getString(5), rs.getInt(6)});
                }
            }
        }
        return hasil;
    }
}
