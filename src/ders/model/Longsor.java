package ders.model;

/** INHERITANCE: Longsor turunan Bencana. Ambang volume: <100 m3 longsor kecil, 100-999 menutup jalan/rumah, 1.000-9.999 permukiman, >=10.000 longsor besar. */
public class Longsor extends Bencana {
    private static final long serialVersionUID = 1L;

    public Longsor(String lokasi, int jumlahKorban, double parameter) {
        super(lokasi, jumlahKorban, parameter);
    }

    @Override public String getJenis() { return "Longsor"; }
    @Override public String getLabelParameter() { return "Volume material (m3)"; }
    @Override public double getBatasMaksimalParameter() { return 5000000; }
    @Override public String getKeahlianDibutuhkan() { return "SAR"; }
    @Override public String getPeralatanDisarankan() { return "Alat Berat"; }

    @Override protected Keparahan keparahanDariParameter() {
        return klasifikasi(getParameter(), 100, 1000, 10000);
    }

    /** POLYMORPHISM: rumus prioritas khusus Longsor (bonus maksimum 10 poin). */
    @Override public int hitungPrioritas() {
        return batasi(skorDasar() + Math.min(getParameter() / 100.0, 10));
    }
}