package ders.model;

import ders.exception.StatusTidakValidException;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Laporan kejadian bencana.
 * COMPOSITION: Penugasan dibuat dan dimiliki oleh LaporanKejadian (tidak berdiri sendiri).
 * ASSOCIATION: LaporanKejadian berelasi dengan satu Bencana.
 */
public class LaporanKejadian implements Serializable, Comparable<LaporanKejadian> {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final Bencana bencana;
    private final LocalDateTime waktu;
    private final Penugasan penugasan = new Penugasan();
    private Status status;

    public LaporanKejadian(String id, Bencana bencana) {
        this(id, bencana, LocalDateTime.now(), Status.DILAPORKAN);
    }

    /** Constructor pemulihan data (mis. dari database) dengan waktu dan status yang sudah ada. */
    public LaporanKejadian(String id, Bencana bencana, LocalDateTime waktu, Status status) {
        if (bencana == null) throw new IllegalArgumentException("Data bencana wajib diisi");
        this.id = id;
        this.bencana = bencana;
        this.waktu = waktu;
        this.status = status;
    }

    public String getId() { return id; }
    public Bencana getBencana() { return bencana; }
    public LocalDateTime getWaktu() { return waktu; }
    public Penugasan getPenugasan() { return penugasan; }
    public Status getStatus() { return status; }
    public int getPrioritas() { return bencana.hitungPrioritas(); }

    /** Laporan hanya boleh dihapus setelah penanganannya selesai. */
    public boolean bisaDihapus() { return status == Status.SELESAI; }

    public void majuStatus() throws StatusTidakValidException {
        if (status == Status.SELESAI) throw new StatusTidakValidException("Laporan sudah selesai ditangani");
        status = status.berikutnya();
    }

    /** Urutan antrean: prioritas tertinggi dahulu; jika sama, laporan yang lebih awal. */
    @Override public int compareTo(LaporanKejadian o) {
        int c = Integer.compare(o.getPrioritas(), this.getPrioritas());
        return c != 0 ? c : this.waktu.compareTo(o.waktu);
    }

    public String getRingkasan() {
        return id + " - " + bencana.getJenis() + "\n"
            + "Lokasi    : " + bencana.getLokasi() + "\n"
            + bencana.getLabelParameter() + " : " + bencana.getParameter() + "\n"
            + "Korban    : " + bencana.getJumlahKorban() + " orang\n"
            + "Keparahan : " + bencana.getKeparahan() + "\n"
            + "Prioritas : " + getPrioritas() + "/100\n"
            + "Status    : " + status + "\n\n"
            + penugasan.ringkasan();
    }
}
