package ders.model;

/** INHERITANCE: PetugasMedis turunan dari Petugas dengan tugas yang di-override (POLYMORPHISM). */
public class PetugasMedis extends Petugas {
    private static final long serialVersionUID = 1L;
    public PetugasMedis(String id, String nama) { super(id, nama); }
    @Override public String getKeahlian() { return "MEDIS"; }
    @Override public String getTugas() { return "Pertolongan pertama dan perawatan korban luka"; }
}
