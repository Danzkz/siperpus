package perpus.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Peminjaman {

    private String no;
    private LocalDate tanggal;
    private LocalDate jatuhTempo;
    private Anggota anggota;       // aggregation: anggota ada tanpa peminjaman
    private Petugas petugas;       // association
    private String status = "DIPINJAM";
    private final List<DetailPeminjaman> details = new ArrayList<>();   // composition

    public Peminjaman() { }

    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        this.no = no;
        setTanggal(tanggal);
        setAnggota(anggota);
        this.petugas = petugas;
        this.jatuhTempo = tanggal.plusDays(anggota.getLamaPinjam());    // aturan dari subclass
    }

    /** Menambah detail; bila koleksi yang sama sudah ada, jumlahnya digabung. */
    public void tambahDetail(DetailPeminjaman baru) {
        for (DetailPeminjaman d : details) {
            if (d.getKoleksi().getKode().equals(baru.getKoleksi().getKode())) {
                d.setJumlah(d.getJumlah() + baru.getJumlah());
                return;
            }
        }
        details.add(baru);
    }

    public int getTotalJumlah() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Loop atas daftar detail tanpa instanceof/if jenis: polymorphism. */
    public long hitungDenda(LocalDate tglKembali) {
        for (DetailPeminjaman d : details) {
            d.hitungDenda(jatuhTempo, tglKembali);
        }
        return getTotalDenda();
    }

    public long getTotalDenda() {
        long total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }

    public List<DetailPeminjaman> getDetails() { return Collections.unmodifiableList(details); }

    public String getNo() { return no; }

    public void setNo(String no) {
        if (no == null || no.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor peminjaman tidak boleh kosong.");
        }
        this.no = no;
    }

    public LocalDate getTanggal() { return tanggal; }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public LocalDate getJatuhTempo() { return jatuhTempo; }

    public void setJatuhTempo(LocalDate jatuhTempo) { this.jatuhTempo = jatuhTempo; }

    public Anggota getAnggota() { return anggota; }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota harus dipilih.");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() { return petugas; }

    public void setPetugas(Petugas petugas) { this.petugas = petugas; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}
