package ders.test;

import ders.exception.*;
import ders.model.*;
import ders.service.*;
import java.io.File;
import java.util.List;

/** Pengujian logika bisnis DERS; hasil dicetak sebagai daftar LULUS/GAGAL. */
public class SkenarioUji {
    private static int nomor = 0, lulus = 0;

    private interface Uji { boolean jalankan() throws Exception; }

    private static void uji(String nama, Uji u) {
        nomor++;
        boolean ok;
        String catatan = "";
        try { ok = u.jalankan(); }
        catch (Exception e) { ok = false; catatan = " (exception tak terduga: " + e + ")"; }
        if (ok) lulus++;
        System.out.printf("TC-%02d | %-6s | %s%s%n", nomor, ok ? "LULUS" : "GAGAL", nama, catatan);
    }

    private static Posko poskoBaru() { Posko p = new Posko(); p.isiDataAwal(); return p; }

    private static Bencana banjirBerat() { return Bencana.buat("Banjir", "Desa A", 40, 120); }

    public static void main(String[] args) {
        uji("Membuat laporan valid -> ID LAP-001, status Dilaporkan", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            return l.getId().equals("LAP-001") && l.getStatus() == Status.DILAPORKAN;
        });

        uji("Lokasi kosong ditolak (IllegalArgumentException)", () -> {
            try { Bencana.buat("Gempa", "  ", 1, 5); return false; }
            catch (IllegalArgumentException e) { return true; }
        });

        uji("Polimorfisme: prioritas Gempa kritis > Banjir ringan", () -> {
            Bencana gempa = Bencana.buat("Gempa", "Kota B", 100, 7);
            Bencana banjir = Bencana.buat("Banjir", "Desa C", 0, 10);
            return gempa.hitungPrioritas() > banjir.hitungPrioritas() && gempa.hitungPrioritas() <= 100;
        });

        uji("Antrean prioritas terurut menurun (PriorityQueue)", () -> {
            Posko p = poskoBaru();
            p.buatLaporan(Bencana.buat("Banjir", "A", 0, 10));
            p.buatLaporan(Bencana.buat("Gempa", "B", 100, 7));
            p.buatLaporan(Bencana.buat("Kebakaran", "C", 10, 3));
            List<LaporanKejadian> q = p.getAntreanPrioritas();
            return q.get(0).getPrioritas() >= q.get(1).getPrioritas()
                && q.get(1).getPrioritas() >= q.get(2).getPrioritas()
                && q.get(0).getBencana().getJenis().equals("Gempa");
        });

        uji("Verifikasi dua kali -> StatusTidakValidException", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            try { p.verifikasi(l); return false; } catch (StatusTidakValidException e) { return true; }
        });

        uji("Tugaskan petugas dengan keahlian tidak sesuai ditolak", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());   // butuh SAR
            p.verifikasi(l);
            Petugas medis = p.getDaftarPetugas().get(0);          // MEDIS
            try { p.tugaskanPetugas(l, medis); return false; }
            catch (SumberDayaTidakTersediaException e) { return medis.isTersedia(); }
        });

        uji("Alokasi otomatis: petugas SAR terpakai, perahu karet berkurang", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            p.alokasiOtomatis(l);
            long sarBertugas = p.getDaftarPetugas().stream()
                .filter(x -> x.getKeahlian().equals("SAR") && !x.isTersedia()).count();
            int perahu = p.getDaftarPeralatan().stream()
                .filter(a -> a.getNama().equals("Perahu Karet")).findFirst().get().getStokTersedia();
            return sarBertugas == l.getPenugasan().getDaftarPetugas().size() && sarBertugas > 0 && perahu == 4;
        });

        uji("Alokasi peralatan melebihi stok -> SumberDayaTidakTersediaException", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            try { p.alokasikanPeralatan(l, "Perahu Karet", 99); return false; }
            catch (SumberDayaTidakTersediaException e) { return true; }
        });

        uji("Mulai penanganan tanpa petugas ditolak", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            try { p.mulaiPenanganan(l); return false; } catch (StatusTidakValidException e) { return true; }
        });

        uji("Alur lengkap sampai Selesai: petugas & peralatan dikembalikan", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            p.alokasiOtomatis(l);
            p.mulaiPenanganan(l);
            p.selesaikan(l);
            boolean semuaBebas = p.getDaftarPetugas().stream().allMatch(Petugas::isTersedia);
            int perahu = p.getDaftarPeralatan().stream()
                .filter(a -> a.getNama().equals("Perahu Karet")).findFirst().get().getStokTersedia();
            return l.getStatus() == Status.SELESAI && semuaBebas && perahu == 5;
        });

        uji("Pengungsi melebihi kapasitas -> KapasitasPenuhException", () -> {
            LokasiPengungsian l = new LokasiPengungsian("Posko X", 50);
            l.tambahPengungsi(40);
            try { l.tambahPengungsi(11); return false; }
            catch (KapasitasPenuhException e) { return l.getTerisi() == 40; }
        });

        uji("Rekomendasi pengungsian memilih sisa kapasitas paling pas", () -> {
            Posko p = poskoBaru();   // 200, 100, 80
            return p.rekomendasiPengungsian(70).getNama().equals("SD Negeri 1")
                && p.rekomendasiPengungsian(150).getNama().equals("GOR Kota");
        });

        uji("Semua lokasi tidak cukup -> KapasitasPenuhException", () -> {
            Posko p = poskoBaru();
            try { p.rekomendasiPengungsian(500); return false; } catch (KapasitasPenuhException e) { return true; }
        });

        uji("Simpan & muat data (serialisasi) konsisten", () -> {
            File f = File.createTempFile("ders-uji", ".ser");
            try {
                Posko p = poskoBaru();
                p.buatLaporan(banjirBerat());
                FileRepository repo = new FileRepository(f.getPath());
                repo.simpan(p);
                Posko dimuat = repo.muat();
                return dimuat.getDaftarLaporan().size() == 1
                    && dimuat.getDaftarPetugas().size() == 10
                    && dimuat.getDaftarLaporan().get(0).getBencana().getLokasi().equals("Desa A");
            } finally { f.delete(); }
        });

        uji("Hapus laporan berstatus Selesai berhasil", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l); p.alokasiOtomatis(l); p.mulaiPenanganan(l); p.selesaikan(l);
            p.hapusLaporan(l);
            return p.getDaftarLaporan().isEmpty();
        });

        uji("Hapus laporan yang belum Selesai ditolak", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            try { p.hapusLaporan(l); return false; }
            catch (StatusTidakValidException e) { return p.getDaftarLaporan().size() == 1; }
        });

        uji("Nomor laporan tidak dipakai ulang setelah penghapusan", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l); p.alokasiOtomatis(l); p.mulaiPenanganan(l); p.selesaikan(l);
            p.hapusLaporan(l);
            return p.buatLaporan(banjirBerat()).getId().equals("LAP-002");
        });

        uji("Data rekap per jenis dan per keahlian benar", () -> {
            Posko p = poskoBaru();
            p.buatLaporan(Bencana.buat("Banjir", "A", 10, 50));
            p.buatLaporan(Bencana.buat("Banjir", "B", 5, 20));
            p.buatLaporan(Bencana.buat("Gempa", "C", 30, 6));
            LaporanKejadian l = p.getDaftarLaporan().get(0);
            p.verifikasi(l); p.alokasiOtomatis(l);   // 2 petugas SAR bertugas
            int[] banjir = p.rekapPerJenis().get("Banjir");
            int[] sar = p.rekapPetugas().get("SAR");
            return banjir[0] == 2 && banjir[1] == 15 && p.totalKorban() == 45
                && sar[0] == 4 && sar[1] == 4 - l.getPenugasan().getDaftarPetugas().size();
        });

        uji("Keparahan otomatis: banjir 20 cm tanpa korban RINGAN, 150 cm BERAT, 250 cm KRITIS", () ->
            Bencana.buat("Banjir", "A", 0, 20).getKeparahan() == Keparahan.RINGAN
            && Bencana.buat("Banjir", "A", 0, 150).getKeparahan() == Keparahan.BERAT
            && Bencana.buat("Banjir", "A", 0, 250).getKeparahan() == Keparahan.KRITIS);

        uji("Keparahan otomatis: korban banyak menaikkan level (banjir 20 cm + 25 korban = BERAT)", () ->
            Bencana.buat("Banjir", "A", 25, 20).getKeparahan() == Keparahan.BERAT
            && Bencana.buat("Banjir", "A", 120, 20).getKeparahan() == Keparahan.KRITIS);

        uji("Keparahan otomatis: gempa M5,6 BERAT; M5,6 dengan 300 korban KRITIS (seperti Cianjur)", () ->
            Bencana.buat("Gempa", "A", 0, 5.6).getKeparahan() == Keparahan.BERAT
            && Bencana.buat("Gempa", "A", 300, 5.6).getKeparahan() == Keparahan.KRITIS
            && Bencana.buat("Gempa", "A", 0, 3.2).getKeparahan() == Keparahan.RINGAN);

        uji("Keparahan otomatis: longsor 500 m3 SEDANG, kebakaran 2 rumah RINGAN, 60 bangunan KRITIS", () ->
            Bencana.buat("Longsor", "A", 0, 500).getKeparahan() == Keparahan.SEDANG
            && Bencana.buat("Kebakaran", "A", 0, 2).getKeparahan() == Keparahan.RINGAN
            && Bencana.buat("Kebakaran", "A", 0, 60).getKeparahan() == Keparahan.KRITIS);

        uji("Banjir 1000 cm + 11 korban = KRITIS; 100000 cm ditolak (tidak masuk akal)", () -> {
            boolean kritis = Bencana.buat("Banjir", "A", 11, 1000).getKeparahan() == Keparahan.KRITIS;
            try { Bencana.buat("Banjir", "A", 11, 100000); return false; }
            catch (IllegalArgumentException e) { return kritis; }
        });

        uji("Barang baru dengan nama sama (beda huruf/spasi) ditolak, tidak membuat duplikat", () -> {
            Posko p = poskoBaru();
            int sebelum = p.getDaftarPeralatan().size();
            try { p.tambahPeralatan("  perahu   KARET ", 5); return false; }
            catch (IllegalArgumentException e) { return p.getDaftarPeralatan().size() == sebelum; }
        });

        uji("Tambah stok barang lama menambah jumlah pada barang yang sama", () -> {
            Posko p = poskoBaru();
            p.tambahStok("ambulans", 4);                     // huruf kecil tetap dikenali
            Peralatan a = p.cariPeralatan("Ambulans");
            return a.getStokTotal() == 7 && a.getStokTersedia() == 7 && p.getDaftarPeralatan().size() == 6;
        });

        uji("Alokasi peralatan: stok habis lalu ditambah, bisa dipakai lagi", () -> {
            Posko p = poskoBaru();
            LaporanKejadian l = p.buatLaporan(banjirBerat());
            p.verifikasi(l);
            p.alokasikanPeralatan(l, "Ambulans", 3);          // stok 3 -> 0
            Peralatan a = p.cariPeralatan("Ambulans");
            boolean habis = a.getStokTersedia() == 0;
            try { p.alokasikanPeralatan(l, "Ambulans", 1); return false; }
            catch (SumberDayaTidakTersediaException e) { /* sesuai harapan */ }
            p.tambahStok("Ambulans", 3);                      // nama tetap satu
            p.alokasikanPeralatan(l, "ambulans", 2);          // nama huruf kecil tetap berhasil
            return habis && a.getStokTersedia() == 1 && l.getPenugasan().getPeralatan().get("Ambulans") == 5;
        });

        System.out.printf("%nHasil: %d dari %d skenario LULUS%n", lulus, nomor);
        if (lulus != nomor) System.exit(1);
    }
}