package perpus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import perpus.model.Buku;
import perpus.model.Koleksi;
import perpus.model.Skripsi;
import perpus.util.Koneksi;

public class KoleksiDao implements Dao<Koleksi> {

    private static final String SELECT = "SELECT kode, jenis, nama, penulis, stok FROM koleksi";

    @Override
    public void simpan(Koleksi k) throws SQLException {
        if (cariByKode(k.getKode()) != null) {
            throw new IllegalArgumentException("Kode koleksi sudah dipakai: " + k.getKode());
        }
        String sql = "INSERT INTO koleksi (kode, jenis, nama, penulis, stok) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getJenis());
            ps.setString(3, k.getNama());
            ps.setString(4, k.getPenulis());
            ps.setInt(5, k.getStok());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Koleksi k) throws SQLException {
        String sql = "UPDATE koleksi SET jenis=?, nama=?, penulis=?, stok=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getJenis());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getPenulis());
            ps.setInt(4, k.getStok());
            ps.setString(5, k.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Koleksi k) throws SQLException {
        String sql = "DELETE FROM koleksi WHERE kode=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Koleksi tidak dapat dihapus karena sudah dipakai transaksi.");
        }
    }

    @Override
    public List<Koleksi> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading (F1): cari berdasarkan kode / judul / penulis. */
    public List<Koleksi> cari(String kata) throws SQLException {
        return cari(kata, "SEMUA");
    }

    /** Overloading (F1): cari dengan filter jenis (SEMUA / BUKU / SKRIPSI). */
    public List<Koleksi> cari(String kata, String jenis) throws SQLException {
        String sql = SELECT + " WHERE (kode LIKE ? OR nama LIKE ? OR penulis LIKE ?)"
                + " AND (? = 'SEMUA' OR jenis = ?) ORDER BY kode";
        List<Koleksi> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, jenis);
            ps.setString(5, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public Koleksi cariByKode(String kode) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariByKode(c, kode);
        }
    }

    public Koleksi cariByKode(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + " WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Mengubah stok sebesar delta (negatif = berkurang). Mengembalikan false
     * bila stok tidak mencukupi sehingga tidak ada baris yang berubah.
     */
    public boolean ubahStok(Connection c, String kode, int delta) throws SQLException {
        String sql = "UPDATE koleksi SET stok = stok + ? WHERE kode = ? AND stok + ? >= 0";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, kode);
            ps.setInt(3, delta);
            return ps.executeUpdate() > 0;
        }
    }

    private Koleksi map(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String penulis = rs.getString("penulis");
        int stok = rs.getInt("stok");
        if ("SKRIPSI".equals(rs.getString("jenis"))) {
            return new Skripsi(kode, nama, penulis, stok);
        }
        return new Buku(kode, nama, penulis, stok);
    }
}
