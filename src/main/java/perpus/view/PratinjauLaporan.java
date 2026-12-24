package perpus.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import perpus.util.Pesan;
import perpus.util.TabelUtil;

/**
 * Pratinjau laporan di layar. Tombol Cetak memakai JTable.print(): pada dialog
 * cetak pilih "Microsoft Print to PDF" / "Save as PDF" untuk menghasilkan file PDF.
 */
public class PratinjauLaporan extends JDialog {

    private final JTable tabel;
    private final String judul;
    private final String kepalaCetak;
    private final String kakiCetak;

    public PratinjauLaporan(Component induk, String judul, List<String> infoBaris,
                            String[] kolom, List<Object[]> baris, String ringkasan) {
        super(javax.swing.SwingUtilities.getWindowAncestor(induk), "Pratinjau - " + judul, ModalityType.APPLICATION_MODAL);
        this.judul = judul;
        // Header PDF: judul + baris info pertama (No Peminjaman / Periode);
        // footer PDF: ringkasan (total denda) + nomor halaman.
        String kepala = infoBaris.isEmpty() ? judul : judul + "  |  " + infoBaris.get(0);
        this.kepalaCetak = escapeFormat(kepala);
        this.kakiCetak = escapeFormat(ringkasan) + "  |  Halaman {0}";

        DefaultTableModel model = TabelUtil.model(kolom);
        for (Object[] b : baris) {
            model.addRow(b);
        }
        tabel = new JTable(model);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JLabel lbJudul = new JLabel(judul);
        lbJudul.setFont(lbJudul.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        info.add(lbJudul);
        for (String s : infoBaris) {
            info.add(new JLabel(s));
        }

        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        btnCetak.addActionListener(e -> cetak());
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(new JLabel(ringkasan));
        bawah.add(btnCetak);
        bawah.add(btnTutup);

        JPanel isi = new JPanel(new BorderLayout(6, 6));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        isi.add(info, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        setSize(900, 480);
        setLocationRelativeTo(induk);
    }

    /** MessageFormat memperlakukan ' dan { secara khusus, jadi di-escape lebih dulu. */
    private static String escapeFormat(String teks) {
        return teks.replace("'", "''").replace("{", "'{'");
    }

    private void cetak() {
        try {
            tabel.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(kepalaCetak), new MessageFormat(kakiCetak));
        } catch (PrinterException e) {
            Pesan.peringatan(this, "Pencetakan gagal: " + e.getMessage());
        }
    }
}