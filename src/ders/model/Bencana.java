package ders.model;

import java.io.Serializable;

/**
 * ABSTRACTION: kelas abstrak untuk semua jenis bencana.
 * ENCAPSULATION: atribut private final, diakses lewat getter, divalidasi di constructor.
 * Tingkat keparahan TIDAK diinput manual, melainkan ditentukan otomatis dari parameter kejadian
 * (tiap subclass punya ambang sendiri) dan jumlah korban; diambil yang paling tinggi.
 */
public abstract class Bencana implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String[] DAFTAR_JENIS = {"Banjir", "Gempa", "Longsor", "Kebakaran"};

    private final String lokasi;
    private final int jumlahKorban;
    private final double parameter; // nilai khusus tiap jenis (tinggi air, magnitudo, dst.)

    protected Bencana(String lokasi, int jumlahKorban, double parameter) {
        if (lokasi == null || lokasi.isBlank())
            throw new IllegalArgumentException("Lokasi kejadian tidak boleh kosong");
        if (jumlahKorban < 0)
            throw new IllegalArgumentException("Jumlah korban tidak boleh negatif");
        if (parameter < 0)
            throw new IllegalArgumentException(getLabelParameter() + " tidak boleh negatif");
        if (parameter > getBatasMaksimalParameter())
            throw new IllegalArgumentException(getLabelParameter() + " tidak masuk akal (maksimal "
                + format(getBatasMaksimalParameter()) + ")");
        this.lokasi = lokasi.trim();
        this.jumlahKorban = jumlahKorban;
        this.parameter = parameter;
    }

    /** Factory: membuat objek turunan Bencana sesuai jenis yang dipilih. */
    public static Bencana buat(String jenis, String lokasi, int korban, double parameter) {
        switch (jenis) {
            case "Banjir":    return new Banjir(lokasi, korban, parameter);
            case "Gempa":     return new Gempa(lokasi, korban, parameter);
            case "Longsor":   return new Longsor(lokasi, korban, parameter);
            case "Kebakaran": return new Kebakaran(lokasi, korban, parameter);
            default: throw new IllegalArgumentException("Jenis bencana tidak dikenal: " + jenis);
        }
    }

    public String getLokasi() { return lokasi; }
    public int getJumlahKorban() { return jumlahKorban; }
    public double getParameter() { return parameter; }

    /**
     * Keparahan otomatis = yang tertinggi antara klasifikasi parameter kejadian dan klasifikasi korban.
     * Ambang korban (luka/meninggal/hilang): 0-4 ringan, 5-19 sedang, 20-99 berat, 100 ke atas kritis.
     */
    public final Keparahan getKeparahan() {
        Keparahan dariParameter = keparahanDariParameter();
        Keparahan dariKorban = klasifikasi(jumlahKorban, 5, 20, 100);
        return dariParameter.getBobot() >= dariKorban.getBobot() ? dariParameter : dariKorban;
    }

    /** Menentukan keparahan berdasarkan ambang: di bawah 'sedang' = RINGAN, dst. */
    protected static Keparahan klasifikasi(double nilai, double sedang, double berat, double kritis) {
        if (nilai >= kritis) return Keparahan.KRITIS;
        if (nilai >= berat) return Keparahan.BERAT;
        if (nilai >= sedang) return Keparahan.SEDANG;
        return Keparahan.RINGAN;
    }

    /** Skor dasar (maks. 90): bobot keparahan x 15 + korban (dibatasi 100) x 0,3. */
    protected final double skorDasar() {
        return getKeparahan().getBobot() * 15 + Math.min(jumlahKorban, 100) * 0.3;
    }

    /** Membatasi skor akhir pada rentang 0-100. */
    protected final int batasi(double skor) {
        return (int) Math.round(Math.max(0, Math.min(100, skor)));
    }

    private static String format(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    public abstract String getJenis();
    public abstract String getLabelParameter();
    /** Batas atas nilai parameter yang masuk akal; di atasnya dianggap salah input. */
    public abstract double getBatasMaksimalParameter();
    /** Keparahan menurut parameter khusus jenis bencana ini. */
    protected abstract Keparahan keparahanDariParameter();
    /** Keahlian petugas yang dibutuhkan: MEDIS, SAR, atau PEMADAM. */
    public abstract String getKeahlianDibutuhkan();
    public abstract String getPeralatanDisarankan();
    /** Skor prioritas 0-100; semakin tinggi semakin mendesak. */
    public abstract int hitungPrioritas();
}