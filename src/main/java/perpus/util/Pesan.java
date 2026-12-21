package perpus.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Menampilkan pesan ramah kepada pengguna (Q1: exception handling). */
public final class Pesan {

    private Pesan() { }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    /** SQLException -> pesan kesalahan database; kesalahan input/aturan -> peringatan. */
    public static void error(Component parent, Exception e) {
        if (e instanceof SQLException) {
            JOptionPane.showMessageDialog(parent, "Gagal mengakses database.\n" + e.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } else {
            peringatan(parent, e.getMessage());
        }
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static String rupiah(long nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }
}
