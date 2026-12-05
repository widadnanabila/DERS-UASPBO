package ders.model;

import ders.exception.KapasitasPenuhException;
import java.io.Serializable;

/** Lokasi pengungsian dengan kapasitas terbatas. */
public class LokasiPengungsian implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String nama;
    private final int kapasitas;
    private int terisi;

    public LokasiPengungsian(String nama, int kapasitas) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama lokasi tidak boleh kosong");
        if (kapasitas <= 0) throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        this.nama = nama.trim();
        this.kapasitas = kapasitas;
    }

    /** Constructor pemulihan data (mis. dari database). */
    public LokasiPengungsian(String nama, int kapasitas, int terisi) {
        this(nama, kapasitas);
        if (terisi < 0 || terisi > kapasitas)
            throw new IllegalArgumentException("Jumlah terisi harus antara 0 dan kapasitas");
        this.terisi = terisi;
    }

    public String getNama() { return nama; }
    public int getKapasitas() { return kapasitas; }
    public int getTerisi() { return terisi; }
    public int getSisa() { return kapasitas - terisi; }

    public void tambahPengungsi(int jumlah) throws KapasitasPenuhException {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah pengungsi harus lebih dari 0");
        if (jumlah > getSisa())
            throw new KapasitasPenuhException(
                nama + " tidak dapat menampung " + jumlah + " orang (sisa kapasitas " + getSisa() + ")");
        terisi += jumlah;
    }

    @Override public String toString() { return nama + " (sisa " + getSisa() + ")"; }
}
