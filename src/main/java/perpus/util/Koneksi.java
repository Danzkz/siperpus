package perpus.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuka koneksi JDBC. Konfigurasi dibaca dari db.properties. */
public final class Koneksi {

    private static Properties config;

    private Koneksi() { }

    public static Connection getConnection() throws SQLException {
        Properties p = muatConfig();
        try {
            return DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user", "root"),
                    p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke MySQL. Pastikan MySQL sudah berjalan, "
                    + "database 'siperpus' sudah dibuat, dan db.properties benar.\n(" + e.getMessage() + ")", e);
        }
    }

    private static synchronized Properties muatConfig() throws SQLException {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new SQLException("File db.properties tidak ditemukan di folder resources.");
                }
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
            }
            config = p;
        }
        return config;
    }
}
