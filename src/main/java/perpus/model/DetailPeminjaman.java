package perpus.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Bagian dari Peminjaman (composition): tidak berarti tanpa header-nya. */
public class DetailPeminjaman {

    private int id;
    private Koleksi koleksi;
    private int jumlah;
    private LocalDate tglKembali;
    private long denda;

    public DetailPeminjaman() { }

    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        setKoleksi(koleksi);
        setJumlah(jumlah);
    }

    /**
     * Menghitung denda detail ini. Koleksi bertipe superclass (upcasting);
     * rumus denda ditentukan Buku/Skripsi lewat dynamic binding.
     */
    public void hitungDenda(LocalDate jatuhTempo, LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
        int hariTerlambat = (int) Math.max(0, selisih);
        this.tglKembali = tglKembali;
        this.denda = koleksi.hitungDenda(hariTerlambat, jumlah);
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Koleksi getKoleksi() { return koleksi; }

    public void setKoleksi(Koleksi koleksi) {
        if (koleksi == null) {
            throw new IllegalArgumentException("Koleksi harus dipilih.");
        }
        this.koleksi = koleksi;
    }

    public int getJumlah() { return jumlah; }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() { return tglKembali; }

    public void setTglKembali(LocalDate tglKembali) { this.tglKembali = tglKembali; }

    public long getDenda() { return denda; }

    public void setDenda(long denda) { this.denda = denda; }
}
