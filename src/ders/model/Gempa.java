package ders.model;

/** INHERITANCE: Gempa turunan Bencana. Ambang magnitudo: <4 hampir tidak merusak, 4-5,4 kerusakan ringan, 5,5-6,4 kerusakan berat, >=6,5 sangat merusak. */
public class Gempa extends Bencana {
    private static final long serialVersionUID = 1L;

    public Gempa(String lokasi, int jumlahKorban, double parameter) {
        super(lokasi, jumlahKorban, parameter);
    }

    @Override public String getJenis() { return "Gempa"; }
    @Override public String getLabelParameter() { return "Magnitudo (SR)"; }
    @Override public double getBatasMaksimalParameter() { return 10; }
    @Override public String getKeahlianDibutuhkan() { return "SAR"; }
    @Override public String getPeralatanDisarankan() { return "Tenda Darurat"; }

    @Override protected Keparahan keparahanDariParameter() {
        return klasifikasi(getParameter(), 4.0, 5.5, 6.5);
    }

    /** POLYMORPHISM: rumus prioritas khusus Gempa (bonus maksimum 10 poin). */
    @Override public int hitungPrioritas() {
        return batasi(skorDasar() + Math.min(getParameter() * 1.5, 10));
    }
}