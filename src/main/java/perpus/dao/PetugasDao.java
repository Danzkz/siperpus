package perpus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import perpus.model.Petugas;
import perpus.util.Hash;
import perpus.util.Koneksi;

public class PetugasDao {

    /** Mengembalikan petugas bila username dan password cocok, selain itu null. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE username=? AND password=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, Hash.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Petugas cariById(Connection c, int id) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Petugas map(ResultSet rs) throws SQLException {
        return new Petugas(rs.getInt("id"), rs.getString("username"),
                rs.getString("password"), rs.getString("nama"));
    }
}
