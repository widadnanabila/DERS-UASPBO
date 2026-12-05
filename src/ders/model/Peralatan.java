package ders.model;

import ders.exception.SumberDayaTidakTersediaException;
import java.io.Serializable;

/** Peralatan penanganan bencana dengan stok yang dikelola secara terenkapsulasi. */
public class Peralatan implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String nama;
    private int stokTotal;
    private int stokTersedia;

    public Peralatan(String nama, int stok) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama peralatan tidak boleh kosong");
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif");
        this.nama = nama.trim();
        this.stokTotal = stok;
        this.stokTersedia = stok;
    }

    /** Constructor pemulihan data (mis. dari database): stok total dan stok tersedia diketahui. */
    public Peralatan(String nama, int stokTotal, int stokTersedia) {
        this(nama, stokTotal);
        if (stokTersedia < 0 || stokTersedia > stokTotal)
            throw new IllegalArgumentException("Stok tersedia harus antara 0 dan stok total");
        this.stokTersedia = stokTersedia;
    }

    public String getNama() { return nama; }
    @Override public String toString() { return nama + " (tersedia " + stokTersedia + ")"; }
    public int getStokTotal() { return stokTotal; }
    public int getStokTersedia() { return stokTersedia; }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah tambahan stok harus lebih dari 0");
        stokTotal += jumlah;
        stokTersedia += jumlah;
    }

    public void ambil(int jumlah) throws SumberDayaTidakTersediaException {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah peralatan harus lebih dari 0");
        if (jumlah > stokTersedia)
            throw new SumberDayaTidakTersediaException(
                "Stok " + nama + " tidak cukup (diminta " + jumlah + ", tersedia " + stokTersedia + ")");
        stokTersedia -= jumlah;
    }

    public void kembalikan(int jumlah) {
        stokTersedia = Math.min(stokTotal, stokTersedia + jumlah);
    }
}
