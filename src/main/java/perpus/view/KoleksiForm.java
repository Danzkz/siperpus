package perpus.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import perpus.dao.KoleksiDao;
import perpus.model.Buku;
import perpus.model.Koleksi;
import perpus.model.Skripsi;
import perpus.util.Pesan;
import perpus.util.TabelUtil;

/** CRUD master Koleksi (Buku / Skripsi). */
public class KoleksiForm extends JFrame {

    private final KoleksiDao dao = new KoleksiDao();
    private List<Koleksi> daftar = new ArrayList<>();

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"BUKU", "SKRIPSI"});
    private final JTextField tfKode = new JTextField();
    private final JTextField tfNama = new JTextField();
    private final JTextField tfPenulis = new JTextField();
    private final JTextField tfStok = new JTextField();
    private final JTextField tfCari = new JTextField(16);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[] {"SEMUA", "BUKU", "SKRIPSI"});
    private final DefaultTableModel model = TabelUtil.model("Kode", "Jenis", "Judul", "Penulis", "Stok");
    private final JTable tabel = new JTable(model);

    public KoleksiForm() {
        super("Data Koleksi");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Form Koleksi"));
        form.add(new JLabel("Jenis"));
        form.add(cbJenis);
        form.add(new JLabel("Kode"));
        form.add(tfKode);
        form.add(new JLabel("Judul"));
        form.add(tfNama);
        form.add(new JLabel("Penulis"));
        form.add(tfPenulis);
        form.add(new JLabel("Stok"));
        form.add(tfStok);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(buat("Simpan", this::simpan));
        tombol.add(buat("Ubah", this::ubah));
        tombol.add(buat("Hapus", this::hapus));
        tombol.add(buat("Bersihkan", this::bersihkan));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari kode / judul / penulis:"));
        cari.add(tfCari);
        cari.add(cbFilter);
        cari.add(buat("Cari", this::muatData));
        cari.add(buat("Tampilkan Semua", () -> {
            tfCari.setText("");
            cbFilter.setSelectedItem("SEMUA");
            muatData();
        }));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);
        setContentPane(isi);
        setSize(780, 540);
        setLocationRelativeTo(null);
        muatData();
    }

    private JButton buat(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private void muatData() {
        try {
            daftar = dao.cari(tfCari.getText(), (String) cbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Koleksi k : daftar) {
                model.addRow(new Object[] {k.getKode(), k.getJenis(), k.getNama(), k.getPenulis(), k.getStok()});
            }
        } catch (SQLException e) {
            Pesan.error(this, e);
        }
    }

    private Koleksi bacaForm() {
        Koleksi k = "SKRIPSI".equals(cbJenis.getSelectedItem()) ? new Skripsi() : new Buku();
        k.setKode(tfKode.getText());
        k.setNama(tfNama.getText());
        k.setPenulis(tfPenulis.getText());
        try {
            k.setStok(Integer.parseInt(tfStok.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat.");
        }
        return k;
    }

    private Koleksi terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        return daftar.get(baris);
    }

    private void simpan() {
        try {
            dao.simpan(bacaForm());
            Pesan.info(this, "Data koleksi berhasil disimpan.");
            bersihkan();
            muatData();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }

    private void ubah() {
        try {
            Koleksi lama = terpilih();
            Koleksi baru = bacaForm();
            if (!baru.getKode().equals(lama.getKode())) {
                throw new IllegalArgumentException("Kode tidak dapat diubah. Hapus lalu simpan sebagai data baru.");
            }
            dao.ubah(baru);
            Pesan.info(this, "Data koleksi berhasil diubah.");
            bersihkan();
            muatData();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }

    private void hapus() {
        try {
            Koleksi k = terpilih();
            if (!Pesan.konfirmasi(this, "Hapus koleksi " + k.getNama() + "?")) {
                return;
            }
            dao.hapus(k);
            Pesan.info(this, "Data koleksi berhasil dihapus.");
            bersihkan();
            muatData();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= daftar.size()) {
            return;
        }
        Koleksi k = daftar.get(baris);
        cbJenis.setSelectedItem(k.getJenis());
        tfKode.setText(k.getKode());
        tfNama.setText(k.getNama());
        tfPenulis.setText(k.getPenulis());
        tfStok.setText(String.valueOf(k.getStok()));
    }

    private void bersihkan() {
        tabel.clearSelection();
        cbJenis.setSelectedIndex(0);
        tfKode.setText("");
        tfNama.setText("");
        tfPenulis.setText("");
        tfStok.setText("");
    }
}
