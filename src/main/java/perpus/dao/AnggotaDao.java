package perpus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import perpus.model.Anggota;
import perpus.model.Dosen;
import perpus.model.Mahasiswa;
import perpus.util.Koneksi;

public class AnggotaDao implements Dao<Anggota> {

    private static final String SELECT =
            "SELECT id, jenis, no_induk, nama, no_hp, prodi_unit FROM anggota";

    @Override
    public void simpan(Anggota a) throws SQLException {
        if (adaNoInduk(a.getNoInduk(), 0)) {
            throw new IllegalArgumentException("No induk sudah terdaftar: " + a.getNoInduk());
        }
        String sql = "INSERT INTO anggota (jenis, no_induk, nama, no_hp, prodi_unit) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, a);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        if (adaNoInduk(a.getNoInduk(), a.getId())) {
            throw new IllegalArgumentException("No induk sudah dipakai anggota lain: " + a.getNoInduk());
        }
        String sql = "UPDATE anggota SET jenis=?, no_induk=?, nama=?, no_hp=?, prodi_unit=? WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, a);
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Anggota a) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Anggota tidak dapat dihapus karena sudah dipakai transaksi.");
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading (F1): cari berdasarkan nama / no induk. */
    public List<Anggota> cari(String kata) throws SQLException {
        return cari(kata, "SEMUA");
    }

    /** Overloading (F1): cari dengan filter jenis (SEMUA / MAHASISWA / DOSEN). */
    public List<Anggota> cari(String kata, String jenis) throws SQLException {
        String sql = SELECT + " WHERE (nama LIKE ? OR no_induk LIKE ?) AND (? = 'SEMUA' OR jenis = ?) ORDER BY nama";
        List<Anggota> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public Anggota cariById(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariById(c, id);
        }
    }

    /** Versi yang memakai koneksi milik pemanggil (agar ikut dalam satu transaksi). */
    public Anggota cariById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private boolean adaNoInduk(String noInduk, int kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE no_induk=? AND id<>?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noInduk);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Anggota a) throws SQLException {
        ps.setString(1, a.getJenis());
        ps.setString(2, a.getNoInduk());
        ps.setString(3, a.getNama());
        ps.setString(4, a.getNoHp());
        ps.setString(5, a.getProdiUnit());
    }

    private Anggota map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        String noInduk = rs.getString("no_induk");
        String prodiUnit = rs.getString("prodi_unit");
        if ("DOSEN".equals(rs.getString("jenis"))) {
            return new Dosen(id, nama, noHp, noInduk, prodiUnit);
        }
        return new Mahasiswa(id, nama, noHp, noInduk, prodiUnit);
    }
}
