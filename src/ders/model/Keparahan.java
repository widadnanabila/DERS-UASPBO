package ders.model;

/** Tingkat keparahan kejadian bencana beserta bobotnya untuk perhitungan prioritas. */
public enum Keparahan {
    RINGAN(1), SEDANG(2), BERAT(3), KRITIS(4);

    private final int bobot;
    Keparahan(int bobot) { this.bobot = bobot; }
    public int getBobot() { return bobot; }
}
