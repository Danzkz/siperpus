package perpus.model;

public class Dosen extends Anggota {

    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    @Override
    public int getBatasPinjam() { return 5; }  // dosen maksimal 5 koleksi

    @Override
    public int getLamaPinjam() { return 14; }  // 14 hari

    @Override
    public String getJenis() { return "DOSEN"; }

    public String getNidn() { return nidn; }

    public void setNidn(String nidn) {
        if (nidn == null || !nidn.trim().matches("\\d+")) {
            throw new IllegalArgumentException("NIDN harus berupa angka dan tidak boleh kosong.");
        }
        this.nidn = nidn.trim();
    }

    public String getUnit() { return unit; }

    public void setUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Unit tidak boleh kosong.");
        }
        this.unit = unit.trim();
    }

    @Override public String getNoInduk() { return nidn; }
    @Override public void setNoInduk(String noInduk) { setNidn(noInduk); }
    @Override public String getProdiUnit() { return unit; }
    @Override public void setProdiUnit(String prodiUnit) { setUnit(prodiUnit); }
}
