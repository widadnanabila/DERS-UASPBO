package ders.model;

/** INHERITANCE: PetugasSAR turunan dari Petugas dengan tugas yang di-override (POLYMORPHISM). */
public class PetugasSAR extends Petugas {
    private static final long serialVersionUID = 1L;
    public PetugasSAR(String id, String nama) { super(id, nama); }
    @Override public String getKeahlian() { return "SAR"; }
    @Override public String getTugas() { return "Pencarian, penyelamatan, dan evakuasi korban"; }
}
