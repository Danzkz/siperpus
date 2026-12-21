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
import perpus.dao.AnggotaDao;
import perpus.model.Anggota;
import perpus.model.Dosen;
import perpus.model.Mahasiswa;
import perpus.util.Pesan;
import perpus.util.TabelUtil;

/** CRUD master Anggota. Form tidak berisi SQL: semua lewat AnggotaDao. */
public class AnggotaForm extends JFrame {

    private final AnggotaDao dao = new AnggotaDao();
    private List<Anggota> daftar = new ArrayList<>();

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"MAHASISWA", "DOSEN"});
    private final JTextField tfNoInduk = new JTextField();
    private final JTextField tfNama = new JTextField();
    private final JTextField tfNoHp = new JTextField();
    private final JTextField tfProdiUnit = new JTextField();
    private final JTextField tfCari = new JTextField(16);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[] {"SEMUA", "MAHASISWA", "DOSEN"});
    private final DefaultTableModel model = TabelUtil.model("ID", "Jenis", "No Induk (NIM/NIDN)", "Nama", "No HP", "Prodi/Unit");
    private final JTable tabel = new JTable(model);

    public AnggotaForm() {
        super("Data Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Form Anggota"));
        form.add(new JLabel("Jenis"));
        form.add(cbJenis);
        form.add(new JLabel("NIM / NIDN"));
        form.add(tfNoInduk);
        form.add(new JLabel("Nama"));
        form.add(tfNama);
        form.add(new JLabel("No HP"));
        form.add(tfNoHp);
        form.add(new JLabel("Prodi (mahasiswa) / Unit (dosen)"));
        form.add(tfProdiUnit);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(buat("Simpan", this::simpan));
        tombol.add(buat("Ubah", this::ubah));
        tombol.add(buat("Hapus", this::hapus));
        tombol.add(buat("Bersihkan", this::bersihkan));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari nama / NIM / NIDN:"));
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
        setSize(820, 560);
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
            // overloading: cari(kata, jenis)
            daftar = dao.cari(tfCari.getText(), (String) cbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Anggota a : daftar) {
                model.addRow(new Object[] {a.getId(), a.getJenis(), a.getNoInduk(), a.getNama(), a.getNoHp(), a.getProdiUnit()});
            }
        } catch (SQLException e) {
            Pesan.error(this, e);
        }
    }

    private Anggota bacaForm() {
        Anggota a = "DOSEN".equals(cbJenis.getSelectedItem()) ? new Dosen() : new Mahasiswa();
        a.setNama(tfNama.getText());          // setter memvalidasi input
        a.setNoHp(tfNoHp.getText());
        a.setNoInduk(tfNoInduk.getText());
        a.setProdiUnit(tfProdiUnit.getText());
        return a;
    }

    private Anggota terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        return daftar.get(baris);
    }

    private void simpan() {
        try {
            dao.simpan(bacaForm());
            Pesan.info(this, "Data anggota berhasil disimpan.");
            bersihkan();
            muatData();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }

    private void ubah() {
        try {
            Anggota lama = terpilih();
            Anggota baru = bacaForm();
            baru.setId(lama.getId());
            dao.ubah(baru);
            Pesan.info(this, "Data anggota berhasil diubah.");
            bersihkan();
            muatData();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.error(this, e);
        }
    }

    private void hapus() {
        try {
            Anggota a = terpilih();
            if (!Pesan.konfirmasi(this, "Hapus anggota " + a.getNama() + "?")) {
                return;
            }
            dao.hapus(a);
            Pesan.info(this, "Data anggota berhasil dihapus.");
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
        Anggota a = daftar.get(baris);
        cbJenis.setSelectedItem(a.getJenis());
        tfNoInduk.setText(a.getNoInduk());
        tfNama.setText(a.getNama());
        tfNoHp.setText(a.getNoHp());
        tfProdiUnit.setText(a.getProdiUnit());
    }

    private void bersihkan() {
        tabel.clearSelection();
        cbJenis.setSelectedIndex(0);
        tfNoInduk.setText("");
        tfNama.setText("");
        tfNoHp.setText("");
        tfProdiUnit.setText("");
    }
}
