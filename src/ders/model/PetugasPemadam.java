package ders.model;

/** INHERITANCE: PetugasPemadam turunan dari Petugas dengan tugas yang di-override (POLYMORPHISM). */
public class PetugasPemadam extends Petugas {
    private static final long serialVersionUID = 1L;
    public PetugasPemadam(String id, String nama) { super(id, nama); }
    @Override public String getKeahlian() { return "PEMADAM"; }
    @Override public String getTugas() { return "Pemadaman api dan pengamanan area kebakaran"; }
}
