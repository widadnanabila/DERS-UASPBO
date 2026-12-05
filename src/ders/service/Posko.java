package ders.service;

import ders.exception.*;
import ders.model.*;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pusat pengelolaan penanganan bencana.
 * AGGREGATION: Posko menyimpan koleksi Petugas, Peralatan, dan LokasiPengungsian
 * yang keberadaannya tidak bergantung pada Posko.
 * COLLECTION: ArrayList, LinkedHashMap, PriorityQueue, TreeMap, EnumMap.
 */
public class Posko implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<LaporanKejadian> daftarLaporan = new ArrayList<>();
    private final List<Petugas> daftarPetugas = new ArrayList<>();
    private final Map<String, Peralatan> daftarPeralatan = new LinkedHashMap<>();
    private final List<LokasiPengungsian> daftarPengungsian = new ArrayList<>();
    private int counterLaporan = 0;
    private int counterPetugas = 0;

    // ---------------- Data master ----------------
    public Petugas tambahPetugas(String nama, String keahlian) {
        String id = String.format("PTG-%03d", ++counterPetugas);
        Petugas p;
        try {
            p = Petugas.buat(id, nama, keahlian);
        } catch (IllegalArgumentException e) {
            counterPetugas--;   // batalkan penomoran bila input tidak valid
            throw e;
        }
        daftarPetugas.add(p);
        return p;
    }

    /** Normalisasi nama barang agar "ambulans " dan "Ambulans" dianggap barang yang sama. */
    private static String kunci(String nama) {
        return nama == null ? "" : nama.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    /** Mencari barang berdasarkan nama (tanpa membedakan huruf besar/kecil); null jika tidak ada. */
    public Peralatan cariPeralatan(String nama) {
        return daftarPeralatan.get(kunci(nama));
    }

    /** Mendaftarkan jenis barang BARU. Nama yang sudah ada ditolak; gunakan tambahStok(). */
    public Peralatan tambahPeralatan(String nama, int stokAwal) {
        if (kunci(nama).isEmpty()) throw new IllegalArgumentException("Nama peralatan tidak boleh kosong");
        Peralatan ada = cariPeralatan(nama);
        if (ada != null)
            throw new IllegalArgumentException("Barang '" + ada.getNama()
                + "' sudah ada. Gunakan 'Tambah Stok' untuk menambah jumlahnya.");
        Peralatan baru = new Peralatan(nama.trim().replaceAll("\\s+", " "), stokAwal);
        daftarPeralatan.put(kunci(nama), baru);
        return baru;
    }

    /** Menambah stok barang yang sudah terdaftar (nama barang tetap satu). */
    public void tambahStok(String nama, int jumlah) throws DersException {
        Peralatan a = cariPeralatan(nama);
        if (a == null) throw new SumberDayaTidakTersediaException("Barang '" + nama + "' belum terdaftar");
        a.tambahStok(jumlah);
    }

    public LokasiPengungsian tambahPengungsian(String nama, int kapasitas) {
        LokasiPengungsian l = new LokasiPengungsian(nama, kapasitas);
        daftarPengungsian.add(l);
        return l;
    }

    // ---------------- Laporan ----------------
    public LaporanKejadian buatLaporan(Bencana bencana) {
        LaporanKejadian l = new LaporanKejadian(String.format("LAP-%03d", ++counterLaporan), bencana);
        daftarLaporan.add(l);
        return l;
    }

    /** Antrean prioritas laporan aktif (belum selesai), diurutkan lewat PriorityQueue. */
    public List<LaporanKejadian> getAntreanPrioritas() {
        PriorityQueue<LaporanKejadian> pq = new PriorityQueue<>();
        for (LaporanKejadian l : daftarLaporan)
            if (l.getStatus() != Status.SELESAI) pq.add(l);
        List<LaporanKejadian> urut = new ArrayList<>();
        while (!pq.isEmpty()) urut.add(pq.poll());
        return urut;
    }

    /** Laporan aktif berdasarkan prioritas, diikuti laporan yang sudah selesai. */
    public List<LaporanKejadian> getLaporanTerurut() {
        List<LaporanKejadian> hasil = getAntreanPrioritas();
        hasil.addAll(daftarLaporan.stream()
            .filter(l -> l.getStatus() == Status.SELESAI).collect(Collectors.toList()));
        return hasil;
    }

    /** Menghapus laporan; hanya laporan yang sudah berstatus Selesai yang boleh dihapus. */
    public void hapusLaporan(LaporanKejadian l) throws StatusTidakValidException {
        if (!l.bisaDihapus())
            throw new StatusTidakValidException("Hanya laporan berstatus 'Selesai' yang dapat dihapus");
        daftarLaporan.remove(l);
    }

    public void verifikasi(LaporanKejadian l) throws StatusTidakValidException {
        if (l.getStatus() != Status.DILAPORKAN)
            throw new StatusTidakValidException("Hanya laporan berstatus 'Dilaporkan' yang dapat diverifikasi");
        l.majuStatus();
    }

    private void periksaBisaDialokasi(LaporanKejadian l) throws StatusTidakValidException {
        if (l.getStatus() != Status.DIVERIFIKASI && l.getStatus() != Status.DITANGANI)
            throw new StatusTidakValidException("Laporan harus diverifikasi terlebih dahulu dan belum selesai");
    }

    public void tugaskanPetugas(LaporanKejadian l, Petugas p) throws DersException {
        periksaBisaDialokasi(l);
        if (!p.isTersedia())
            throw new SumberDayaTidakTersediaException(p.getNama() + " sedang bertugas");
        String dibutuhkan = l.getBencana().getKeahlianDibutuhkan();
        if (!p.getKeahlian().equals(dibutuhkan))
            throw new SumberDayaTidakTersediaException(
                "Keahlian " + p.getKeahlian() + " tidak sesuai, dibutuhkan " + dibutuhkan);
        p.setTersedia(false);
        l.getPenugasan().tambahPetugas(p);
    }

    public void alokasikanPeralatan(LaporanKejadian l, String namaAlat, int jumlah) throws DersException {
        periksaBisaDialokasi(l);
        Peralatan alat = cariPeralatan(namaAlat);
        if (alat == null)
            throw new SumberDayaTidakTersediaException("Peralatan '" + namaAlat + "' tidak terdaftar");
        alat.ambil(jumlah);
        l.getPenugasan().tambahPeralatan(alat.getNama(), jumlah);
    }

    /** Jumlah petugas yang dibutuhkan berdasarkan skor prioritas. */
    public static int jumlahPetugasDibutuhkan(int prioritas) {
        if (prioritas >= 75) return 4;
        if (prioritas >= 50) return 3;
        if (prioritas >= 25) return 2;
        return 1;
    }

    /** Mekanisme keputusan: alokasi petugas dan peralatan otomatis sesuai prioritas. */
    public String alokasiOtomatis(LaporanKejadian l) throws DersException {
        periksaBisaDialokasi(l);
        Bencana b = l.getBencana();
        int butuh = jumlahPetugasDibutuhkan(l.getPrioritas());
        int terpenuhi = 0;
        for (Petugas p : daftarPetugas) {
            if (terpenuhi >= butuh) break;
            if (p.isTersedia() && p.getKeahlian().equals(b.getKeahlianDibutuhkan())) {
                p.setTersedia(false);
                l.getPenugasan().tambahPetugas(p);
                terpenuhi++;
            }
        }
        if (terpenuhi == 0)
            throw new SumberDayaTidakTersediaException(
                "Tidak ada petugas " + b.getKeahlianDibutuhkan() + " yang tersedia");

        String namaAlat = b.getPeralatanDisarankan();
        Peralatan alat = cariPeralatan(namaAlat);
        String infoAlat;
        if (alat != null && l.getPenugasan().getPeralatan().containsKey(alat.getNama())) {
            infoAlat = namaAlat + " sudah dialokasikan";
        } else if (alat != null && alat.getStokTersedia() > 0) {
            alat.ambil(1);
            l.getPenugasan().tambahPeralatan(alat.getNama(), 1);
            infoAlat = namaAlat + " x1";
        } else {
            infoAlat = namaAlat + " tidak tersedia";
        }
        return terpenuhi + " dari " + butuh + " petugas dialokasikan. Peralatan: " + infoAlat;
    }

    public void mulaiPenanganan(LaporanKejadian l) throws StatusTidakValidException {
        if (l.getStatus() != Status.DIVERIFIKASI)
            throw new StatusTidakValidException("Penanganan hanya dapat dimulai dari status 'Diverifikasi'");
        if (!l.getPenugasan().adaPetugas())
            throw new StatusTidakValidException("Alokasikan minimal satu petugas sebelum memulai penanganan");
        l.majuStatus();
    }

    /** Menyelesaikan laporan: petugas dibebaskan dan peralatan dikembalikan ke stok. */
    public void selesaikan(LaporanKejadian l) throws StatusTidakValidException {
        if (l.getStatus() != Status.DITANGANI)
            throw new StatusTidakValidException("Hanya laporan berstatus 'Ditangani' yang dapat diselesaikan");
        for (Petugas p : l.getPenugasan().getDaftarPetugas()) p.setTersedia(true);
        for (Map.Entry<String, Integer> e : l.getPenugasan().getPeralatan().entrySet()) {
            Peralatan alat = cariPeralatan(e.getKey());
            if (alat != null) alat.kembalikan(e.getValue());
        }
        l.majuStatus();
    }

    // ---------------- Pengungsian ----------------
    /** Memilih lokasi yang cukup dengan sisa kapasitas paling pas (best fit). */
    public LokasiPengungsian rekomendasiPengungsian(int jumlah) throws KapasitasPenuhException {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah pengungsi harus lebih dari 0");
        LokasiPengungsian terbaik = null;
        for (LokasiPengungsian l : daftarPengungsian)
            if (l.getSisa() >= jumlah && (terbaik == null || l.getSisa() < terbaik.getSisa()))
                terbaik = l;
        if (terbaik == null)
            throw new KapasitasPenuhException("Tidak ada lokasi pengungsian yang mampu menampung " + jumlah + " orang");
        return terbaik;
    }

    // ---------------- Rekap ----------------
    public Map<Status, Integer> hitungPerStatus() {
        Map<Status, Integer> m = new EnumMap<>(Status.class);
        for (Status s : Status.values()) m.put(s, 0);
        for (LaporanKejadian l : daftarLaporan) m.merge(l.getStatus(), 1, Integer::sum);
        return m;
    }

    /** Rekap per jenis bencana: {jumlah laporan, total korban}. */
    public Map<String, int[]> rekapPerJenis() {
        Map<String, int[]> m = new LinkedHashMap<>();
        for (String j : Bencana.DAFTAR_JENIS) m.put(j, new int[]{0, 0});
        for (LaporanKejadian l : daftarLaporan) {
            int[] v = m.get(l.getBencana().getJenis());
            v[0]++;
            v[1] += l.getBencana().getJumlahKorban();
        }
        return m;
    }

    /** Rekap petugas per keahlian: {total, tersedia}. */
    public Map<String, int[]> rekapPetugas() {
        Map<String, int[]> m = new LinkedHashMap<>();
        for (String k : new String[]{"MEDIS", "SAR", "PEMADAM"}) m.put(k, new int[]{0, 0});
        for (Petugas p : daftarPetugas) {
            int[] v = m.get(p.getKeahlian());
            v[0]++;
            if (p.isTersedia()) v[1]++;
        }
        return m;
    }

    public int totalKorban() {
        int total = 0;
        for (LaporanKejadian l : daftarLaporan) total += l.getBencana().getJumlahKorban();
        return total;
    }

    /** Mengisi data awal agar aplikasi langsung dapat didemonstrasikan. */
    public void isiDataAwal() {
        String[][] petugas = {
            {"Dr. Andi Pratama", "MEDIS"}, {"Siti Rahma", "MEDIS"}, {"Budi Santoso", "MEDIS"},
            {"Rudi Hartono", "SAR"}, {"Agus Salim", "SAR"}, {"Dewi Lestari", "SAR"}, {"Eko Prasetyo", "SAR"},
            {"Hendra Wijaya", "PEMADAM"}, {"Yusuf Maulana", "PEMADAM"}, {"Fajar Nugraha", "PEMADAM"}};
        for (String[] p : petugas) tambahPetugas(p[0], p[1]);
        tambahPeralatan("Ambulans", 3);
        tambahPeralatan("Perahu Karet", 5);
        tambahPeralatan("Tenda Darurat", 20);
        tambahPeralatan("Mobil Pemadam", 2);
        tambahPeralatan("Alat Berat", 2);
        tambahPeralatan("Genset", 4);
        tambahPengungsian("GOR Kota", 200);
        tambahPengungsian("Aula Kecamatan", 100);
        tambahPengungsian("SD Negeri 1", 80);
    }

    // ---------------- Pemulihan data (dipakai lapisan penyimpanan) ----------------
    void pulihkanPetugas(Petugas p) { daftarPetugas.add(p); }
    void pulihkanPeralatan(Peralatan a) { daftarPeralatan.put(kunci(a.getNama()), a); }
    void pulihkanPengungsian(LokasiPengungsian l) { daftarPengungsian.add(l); }
    void pulihkanLaporan(LaporanKejadian l) { daftarLaporan.add(l); }
    void pulihkanCounter(int laporan, int petugas) { counterLaporan = laporan; counterPetugas = petugas; }
    int getCounterLaporan() { return counterLaporan; }
    int getCounterPetugas() { return counterPetugas; }

    // ---------------- Getter koleksi ----------------
    public List<LaporanKejadian> getDaftarLaporan() { return Collections.unmodifiableList(daftarLaporan); }
    public List<Petugas> getDaftarPetugas() { return Collections.unmodifiableList(daftarPetugas); }
    public Collection<Peralatan> getDaftarPeralatan() { return Collections.unmodifiableCollection(daftarPeralatan.values()); }
    public List<LokasiPengungsian> getDaftarPengungsian() { return Collections.unmodifiableList(daftarPengungsian); }
}