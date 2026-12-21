package perpus.model;

/** Superclass abstract objek yang dipinjam (F3). Denda dihitung subclass lewat overriding (F4). */
public abstract class Koleksi {

    private String kode;
    private String nama;
    private String penulis;
    private int stok;

    public Koleksi() { }

    public Koleksi(String kode, String nama, String penulis, int stok) {
        setKode(kode);
        setNama(nama);
        setPenulis(penulis);
        setStok(stok);
    }

    /** Denda keterlambatan untuk sejumlah unit selama sekian hari. */
    public abstract long hitungDenda(int hari, int jumlah);

    public abstract String getJenis();

    public String getKode() { return kode; }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() { return nama; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getPenulis() { return penulis; }

    public void setPenulis(String penulis) {
        if (penulis == null || penulis.trim().isEmpty()) {
            throw new IllegalArgumentException("Penulis tidak boleh kosong.");
        }
        this.penulis = penulis.trim();
    }

    public int getStok() { return stok; }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (stok " + stok + ")";
    }
}
