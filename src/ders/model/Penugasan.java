package ders.model;

import java.io.Serializable;
import java.util.*;

/** Daftar petugas dan peralatan yang dialokasikan pada satu laporan. */
public class Penugasan implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Petugas> daftarPetugas = new ArrayList<>();
    private final Map<String, Integer> peralatan = new LinkedHashMap<>();

    public void tambahPetugas(Petugas p) { daftarPetugas.add(p); }
    public void tambahPeralatan(String nama, int jumlah) { peralatan.merge(nama, jumlah, Integer::sum); }

    public List<Petugas> getDaftarPetugas() { return Collections.unmodifiableList(daftarPetugas); }
    public Map<String, Integer> getPeralatan() { return Collections.unmodifiableMap(peralatan); }
    public boolean adaPetugas() { return !daftarPetugas.isEmpty(); }

    public String ringkasan() {
        StringBuilder sb = new StringBuilder("Petugas:\n");
        if (daftarPetugas.isEmpty()) sb.append("  (belum ada)\n");
        for (Petugas p : daftarPetugas) sb.append("  - ").append(p).append('\n');
        sb.append("Peralatan:\n");
        if (peralatan.isEmpty()) sb.append("  (belum ada)\n");
        peralatan.forEach((n, j) -> sb.append("  - ").append(n).append(" x").append(j).append('\n'));
        return sb.toString();
    }
}
