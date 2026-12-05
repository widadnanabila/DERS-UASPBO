package ders.model;

import java.io.Serializable;

/** ABSTRACTION + ENCAPSULATION: kelas dasar petugas penanganan bencana. */
public abstract class Petugas implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String nama;
    private boolean tersedia = true;

    protected Petugas(String id, String nama) {
        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama petugas tidak boleh kosong");
        this.id = id;
        this.nama = nama.trim();
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    /** Factory: membuat objek turunan Petugas sesuai keahlian (MEDIS, SAR, PEMADAM). */
    public static Petugas buat(String id, String nama, String keahlian) {
        switch (keahlian) {
            case "MEDIS":   return new PetugasMedis(id, nama);
            case "SAR":     return new PetugasSAR(id, nama);
            case "PEMADAM": return new PetugasPemadam(id, nama);
            default: throw new IllegalArgumentException("Keahlian tidak dikenal: " + keahlian);
        }
    }

    public abstract String getKeahlian();
    public abstract String getTugas();

    @Override public String toString() { return id + " - " + nama + " (" + getKeahlian() + ")"; }
}
