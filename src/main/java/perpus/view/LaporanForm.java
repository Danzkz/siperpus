package perpus.view;

import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import perpus.dao.LaporanDao;
import perpus.util.Pesan;

public class LaporanForm extends JFrame {

    private final LaporanDao dao = new LaporanDao();
    private final JTextField tfNo = new JTextField("PJM-20261201-001", 18);
    private final JTextField tfAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField tfAkhir = new JTextField(LocalDate.now().toString(), 10);

    public LaporanForm() {
        super("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l1.setBorder(BorderFactory.createEmptyBorder(16, 10, 10, 10));
        l1.add(new JLabel("No peminjaman:"));
        l1.add(tfNo);
        l1.add(buat("Pratinjau Bukti Peminjaman", this::tampilkanL1));

        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l2.setBorder(BorderFactory.createEmptyBorder(16, 10, 10, 10));
        l2.add(new JLabel("Tanggal awal:"));
        l2.add(tfAwal);
        l2.add(new JLabel("Tanggal akhir:"));
        l2.add(tfAkhir);
        l2.add(buat("Pratinjau Rekap", this::tampilkanL2));

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("L1 - Bukti Peminjaman", l1);
        tab.addTab("L2 - Rekap per Periode", l2);
        setContentPane(tab);
        setSize(720, 160);
        setLocationRelativeTo(null);
    }

    private JButton buat(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private void tampilkanL1() {
        try {
            String no = tfNo.getText().trim();
            if (no.isEmpty()) {
                throw new IllegalArgumentException("Nomor peminjaman wajib diisi.");
            }
            List<Object[]> data = dao.buktiPeminjaman(no);
            if (data.isEmpty()) {
                throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan.");
            }
            Object[] h = data.get(0);
            List<String> info = new ArrayList<>();
            info.add("No Peminjaman : " + h[0]);
            info.add("Tanggal       : " + h[1] + "   (jatuh tempo " + h[2] + ")");
            info.add("Anggota       : " + h[3]);
            info.add("Petugas       : " + h[4]);

            List<Object[]> baris = new ArrayList<>();
            long totalDenda = 0;
            for (Object[] r : data) {
                baris.add(new Object[] {r[5], r[6], r[7], r[8], r[9], Pesan.rupiah((Long) r[10])});
                totalDenda += (Long) r[10];
            }
            String[] kolom = {"Kode", "Judul", "Jenis", "Jumlah", "Tgl Kembali", "Denda"};
            new PratinjauLaporan(this, "BUKTI PEMINJAMAN PERPUSTAKAAN PRODI SI", info, kolom, baris,
                    "Total denda: " + Pesan.rupiah(totalDenda)).setVisible(true);
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.error(this, e);
        }
    }

    private void tampilkanL2() {
        try {
            LocalDate awal;
            LocalDate akhir;
            try {
                awal = LocalDate.parse(tfAwal.getText().trim());
                akhir = LocalDate.parse(tfAkhir.getText().trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-12-01.");
            }
            if (akhir.isBefore(awal)) {
                throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal.");
            }
            List<Object[]> data = dao.rekapPerPeriode(awal, akhir);
            List<Object[]> baris = new ArrayList<>();
            long totalDenda = 0;
            for (Object[] r : data) {
                baris.add(new Object[] {r[0], r[1], r[2], r[3], r[4], Pesan.rupiah((Long) r[5])});
                totalDenda += (Long) r[5];
            }
            List<String> info = new ArrayList<>();
            info.add("Periode: " + awal + " s.d. " + akhir);
            String[] kolom = {"No Induk", "Nama", "Jenis", "Jml Transaksi", "Jml Koleksi", "Total Denda"};
            new PratinjauLaporan(this, "REKAP PEMINJAMAN PER PERIODE", info, kolom, baris,
                    "Total denda: " + Pesan.rupiah(totalDenda)).setVisible(true);
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.error(this, e);
        }
    }
}
