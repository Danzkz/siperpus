package perpus.model;

public class Skripsi extends Koleksi {

    public static final int DENDA_PER_HARI = 3000;   // Rp3.000 per unit per hari

    public Skripsi() {
        super();
    }

    public Skripsi(String kode, String nama, String penulis, int stok) {
        super(kode, nama, penulis, stok);
    }

    @Override
    public long hitungDenda(int hari, int jumlah) {
        if (hari <= 0 || jumlah <= 0) {
            return 0;
        }
        return (long) hari * jumlah * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() { return "SKRIPSI"; }
}
