package perpus.view;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import perpus.util.Sesi;

public class MenuUtama extends JFrame {

    public MenuUtama() {
        super("SIPerpus - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new GridLayout(0, 1, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        isi.add(new JLabel("Petugas: " + Sesi.getPetugas().getNama(), SwingConstants.CENTER));
        isi.add(tombol("Data Anggota", () -> new AnggotaForm().setVisible(true)));
        isi.add(tombol("Data Koleksi (Buku / Skripsi)", () -> new KoleksiForm().setVisible(true)));
        isi.add(tombol("Transaksi Peminjaman & Pengembalian", () -> new TransaksiForm().setVisible(true)));
        isi.add(tombol("Laporan", () -> new LaporanForm().setVisible(true)));
        isi.add(tombol("Keluar", () -> {
            Sesi.setPetugas(null);
            dispose();
            new LoginForm().setVisible(true);
        }));

        setContentPane(isi);
        setSize(380, 380);
        setLocationRelativeTo(null);
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }
}
