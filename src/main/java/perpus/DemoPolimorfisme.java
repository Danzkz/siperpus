package perpus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import perpus.model.Anggota;
import perpus.model.Buku;
import perpus.model.DetailPeminjaman;
import perpus.model.Dosen;
import perpus.model.Koleksi;
import perpus.model.Mahasiswa;
import perpus.model.Peminjaman;
import perpus.model.Petugas;
import perpus.model.Skripsi;

/** Demo konsol polymorphism (bukti Hari 1). Tidak butuh database. */
public class DemoPolimorfisme {

    public static void main(String[] args) {
        List<Anggota> anggota = new ArrayList<>();           // upcasting
        anggota.add(new Mahasiswa(1, "Andi Saputra", "081234500001", "202553001", "Sistem Informasi"));
        anggota.add(new Dosen(2, "Dr. Hendra Wijaya", "081234500005", "0610018801", "Prodi SI"));
        for (Anggota a : anggota) {
            System.out.println(a + " -> batas " + a.getBatasPinjam() + " koleksi, lama " + a.getLamaPinjam() + " hari");
        }

        Koleksi buku = new Buku("B001", "Pemrograman Java Dasar", "Budi Raharjo", 5);
        Koleksi skripsi = new Skripsi("S001", "Sistem Informasi Akademik", "Ahmad Fauzi", 2);

        Peminjaman p = new Peminjaman("PJM-DEMO-001", LocalDate.of(2026, 12, 1), anggota.get(0), new Petugas());
        p.tambahDetail(new DetailPeminjaman(buku, 1));
        p.tambahDetail(new DetailPeminjaman(skripsi, 1));
        System.out.println("Jatuh tempo : " + p.getJatuhTempo());
        long denda = p.hitungDenda(LocalDate.of(2026, 12, 10));   // terlambat 2 hari
        System.out.println("Total denda : " + denda + " (diharapkan 2x1000 + 2x3000 = 8000)");
    }
}
