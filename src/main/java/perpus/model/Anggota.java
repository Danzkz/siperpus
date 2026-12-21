package perpus.model;

/** Superclass abstract aktor (F3). Aturan pinjam ditentukan subclass lewat overriding (F4). */
public abstract class Anggota {

    private int id;
    private String nama;
    private String noHp;

    public Anggota() { }                                   // F1: constructor kosong

    public Anggota(int id, String nama, String noHp) {     // F1: constructor berparameter
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    // ---- aturan bisnis: wajib di-override ----
    public abstract int getBatasPinjam();
    public abstract int getLamaPinjam();
    public abstract String getJenis();
    public abstract String getNoInduk();
    public abstract void setNoInduk(String noInduk);
    public abstract String getProdiUnit();
    public abstract void setProdiUnit(String prodiUnit);

    // ---- encapsulation: setter menolak nilai tidak sah (F2) ----
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() { return noHp; }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit.");
        }
        this.noHp = noHp.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}
