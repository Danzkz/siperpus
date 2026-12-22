package perpus.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import perpus.dao.AnggotaDao;
import perpus.dao.KoleksiDao;
import perpus.dao.PeminjamanDao;
import perpus.model.Anggota;
import perpus.model.DetailPeminjaman;
import perpus.model.Koleksi;
import perpus.model.Peminjaman;
import perpus.service.PeminjamanService;
import perpus.util.Pesan;
import perpus.util.Sesi;
import perpus.util.TabelUtil;

/** Transaksi master-detail: tab Peminjaman dan tab Pengembalian. */
public class TransaksiForm extends JFrame {

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();

    // ---- tab peminjaman ----
    private final JComboBox<Anggota> cbAnggota = new JComboBox<>();
    private final JComboBox<Koleksi> cbKoleksi = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JLabel lbInfo = new JLabel(" ");
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();
    private final DefaultTableModel modelKeranjang = TabelUtil.model("Kode", "Judul", "Jenis", "Jumlah");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);

    // ---- tab pengembalian ----
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[] {"SEMUA", "DIPINJAM", "KEMBALI"});
    private final JTextField tfTglKembali = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modelDaftar =
            TabelUtil.model("No Peminjaman", "Tanggal", "Jatuh Tempo", "Anggota", "Status", "Jumlah Unit");
    private final JTable tabelDaftar = new JTable(modelDaftar);

    public TransaksiForm() {
        super("Transaksi Peminjaman dan Pengembalian");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Peminjaman Baru", buatTabPinjam());
        tab.addTab("Pengembalian / Daftar Transaksi", buatTabKembali());
        setContentPane(tab);
        setSize(860, 560);
        setLocationRelativeTo(null);
        muatCombo();
        muatDaftar();
    }

    private JPanel buatTabPinjam() {
        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pilih.add(new JLabel("Anggota:"));
        pilih.add(cbAnggota);
        pilih.add(new JLabel("Koleksi:"));
        pilih.add(cbKoleksi);
        pilih.add(new JLabel("Jumlah:"));
        pilih.add(spJumlah);
        pilih.add(buat("Tambah ke Daftar", this::tambahKeDaftar));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(pilih, BorderLayout.NORTH);
        atas.add(lbInfo, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(buat("Hapus Baris", this::hapusBaris));
        bawah.add(buat("Simpan Transaksi", this::simpanTransaksi));

        cbAnggota.addActionListener(e -> tampilkanAturan());

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatTabKembali() {
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Status:"));
        atas.add(cbStatus);
        atas.add(buat("Tampilkan", this::muatDaftar));

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(new JLabel("Tanggal kembali (yyyy-MM-dd):"));
        bawah.add(tfTglKembali);
        bawah.add(buat("Proses Pengembalian", this::prosesKembali));

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelDaftar), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JButton buat(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private void muatCombo() {
        try {
            cbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) {
                cbAnggota.addItem(a);
            }
            cbKoleksi.removeAllItems();
            for (Koleksi k : koleksiDao.cariSemua()) {
                cbKoleksi.addItem(k);
            }
        } catch (SQLException e) {
            Pesan.error(this, e);
        }
    }

    private void tampilkanAturan() {
        Anggota a = (Anggota) cbAnggota.getSelectedItem();
        if (a != null) {
            lbInfo.setText("  Aturan " + a.getJenis() + ": maksimal " + a.getBatasPinjam()
                    + " koleksi, lama pinjam " + a.getLamaPinjam() + " hari.");
        }
    }

    private void tambahKeDaftar() {
        try {
            Koleksi k = (Koleksi) cbKoleksi.getSelectedItem();
            if (k == null) {
                throw new IllegalArgumentException("Pilih koleksi terlebih dahulu.");
            }
            int jumlah = (Integer) spJumlah.getValue();
            if (jumlah > k.getStok()) {
                throw new IllegalArgumentException("Stok " + k.getNama() + " hanya " + k.getStok() + ".");
            }
            for (DetailPeminjaman d : keranjang) {
                if (d.getKoleksi().getKode().equals(k.getKode())) {
                    d.setJumlah(d.getJumlah() + jumlah);
                    tampilkanKeranjang();
                    return;
                }
            }
            keranjang.add(new DetailPeminjaman(k, jumlah));
            tampilkanKeranjang();
        } catch (IllegalArgumentException e) {
            Pesan.error(this, e);
        }
    }

    private void hapusBaris() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) {
            Pesan.peringatan(this, "Pilih baris yang akan dihapus.");
            return;
        }
        keranjang.remove(baris);
        tampilkanKeranjang();
    }

    private void tampilkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailPeminjaman d : keranjang) {
            Koleksi k = d.getKoleksi();
            modelKeranjang.addRow(new Object[] {k.getKode(), k.getNama(), k.getJenis(), d.getJumlah()});
        }
    }

    private void simpanTransaksi() {
        try {
            Anggota a = (Anggota) cbAnggota.getSelectedItem();
            if (a == null) {
                throw new IllegalArgumentException("Pilih anggota terlebih dahulu.");
            }
            Peminjaman p = new Peminjaman(null, LocalDate.now(), a, Sesi.getPetugas());
            for (DetailPeminjaman d : keranjang) {
                p.tambahDetail(d);
            }
            service.pinjam(p);
            Pesan.info(this, "Transaksi tersimpan: " + p.getNo() + "\nJatuh tempo: " + p.getJatuhTempo());
            keranjang.clear();
            tampilkanKeranjang();
            muatCombo();
            muatDaftar();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }

    private void muatDaftar() {
        try {
            modelDaftar.setRowCount(0);
            for (Object[] baris : peminjamanDao.daftar((String) cbStatus.getSelectedItem())) {
                modelDaftar.addRow(baris);
            }
        } catch (SQLException e) {
            Pesan.error(this, e);
        }
    }

    private void prosesKembali() {
        try {
            int baris = tabelDaftar.getSelectedRow();
            if (baris < 0) {
                throw new IllegalArgumentException("Pilih transaksi pada tabel terlebih dahulu.");
            }
            String no = (String) modelDaftar.getValueAt(baris, 0);
            LocalDate tgl;
            try {
                tgl = LocalDate.parse(tfTglKembali.getText().trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-12-20.");
            }
            Peminjaman p = service.kembalikan(no, tgl);
            Pesan.info(this, "Pengembalian " + no + " berhasil.\nTotal denda: " + Pesan.rupiah(p.getTotalDenda()));
            muatCombo();
            muatDaftar();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }
}
