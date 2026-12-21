package perpus.model;

public class Mahasiswa extends Anggota {

    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);                 // F3: memanggil super(...)
        setNim(nim);
        setProdi(prodi);
    }

    @Override
    public int getBatasPinjam() { return 3; }  // mahasiswa maksimal 3 koleksi

    @Override
    public int getLamaPinjam() { return 7; }   // 7 hari

    @Override
    public String getJenis() { return "MAHASISWA"; }

    public String getNim() { return nim; }

    public void setNim(String nim) {
        if (nim == null || !nim.trim().matches("\\d+")) {
            throw new IllegalArgumentException("NIM harus berupa angka dan tidak boleh kosong.");
        }
        this.nim = nim.trim();
    }

    public String getProdi() { return prodi; }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.trim().isEmpty()) {
            throw new IllegalArgumentException("Prodi tidak boleh kosong.");
        }
        this.prodi = prodi.trim();
    }

    @Override public String getNoInduk() { return nim; }
    @Override public void setNoInduk(String noInduk) { setNim(noInduk); }
    @Override public String getProdiUnit() { return prodi; }
    @Override public void setProdiUnit(String prodiUnit) { setProdi(prodiUnit); }
}
