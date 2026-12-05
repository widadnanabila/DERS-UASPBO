package ders.model;

/** INHERITANCE: Kebakaran turunan Bencana. Ambang bangunan: 1-2 rumah tunggal, 3-9 beberapa rumah, 10-49 permukiman padat, >=50 kebakaran besar (kawasan/pasar). */
public class Kebakaran extends Bencana {
    private static final long serialVersionUID = 1L;

    public Kebakaran(String lokasi, int jumlahKorban, double parameter) {
        super(lokasi, jumlahKorban, parameter);
    }

    @Override public String getJenis() { return "Kebakaran"; }
    @Override public String getLabelParameter() { return "Bangunan terbakar"; }
    @Override public double getBatasMaksimalParameter() { return 5000; }
    @Override public String getKeahlianDibutuhkan() { return "PEMADAM"; }
    @Override public String getPeralatanDisarankan() { return "Mobil Pemadam"; }

    @Override protected Keparahan keparahanDariParameter() {
        return klasifikasi(getParameter(), 3, 10, 50);
    }

    /** POLYMORPHISM: rumus prioritas khusus Kebakaran (bonus maksimum 10 poin). */
    @Override public int hitungPrioritas() {
        return batasi(skorDasar() + Math.min(getParameter() * 2, 10));
    }
}