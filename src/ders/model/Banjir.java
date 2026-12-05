package ders.model;

/** INHERITANCE: Banjir turunan Bencana. Ambang tinggi air: <30 cm genangan, 30-99 cm setinggi lutut-pinggang, 100-199 cm setinggi dada, >=200 cm rumah terendam. */
public class Banjir extends Bencana {
    private static final long serialVersionUID = 1L;

    public Banjir(String lokasi, int jumlahKorban, double parameter) {
        super(lokasi, jumlahKorban, parameter);
    }

    @Override public String getJenis() { return "Banjir"; }
    @Override public String getLabelParameter() { return "Tinggi air (cm)"; }
    @Override public double getBatasMaksimalParameter() { return 1000; }
    @Override public String getKeahlianDibutuhkan() { return "SAR"; }
    @Override public String getPeralatanDisarankan() { return "Perahu Karet"; }

    @Override protected Keparahan keparahanDariParameter() {
        return klasifikasi(getParameter(), 30, 100, 200);
    }

    /** POLYMORPHISM: rumus prioritas khusus Banjir (bonus maksimum 10 poin). */
    @Override public int hitungPrioritas() {
        return batasi(skorDasar() + Math.min(getParameter() / 10.0, 10));
    }
}