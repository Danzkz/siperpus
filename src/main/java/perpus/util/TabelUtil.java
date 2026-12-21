package perpus.util;

import javax.swing.table.DefaultTableModel;

public final class TabelUtil {

    private TabelUtil() { }

    /** Model tabel yang selnya tidak bisa diedit langsung. */
    public static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolomKe) {
                return false;
            }
        };
    }
}
