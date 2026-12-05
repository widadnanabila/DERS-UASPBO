package ders.model;

/** Status penanganan laporan: DILAPORKAN -> DIVERIFIKASI -> DITANGANI -> SELESAI. */
public enum Status {
    DILAPORKAN("Dilaporkan"), DIVERIFIKASI("Diverifikasi"), DITANGANI("Ditangani"), SELESAI("Selesai");

    private final String label;
    Status(String label) { this.label = label; }
    public String getLabel() { return label; }

    /** Status berikutnya dalam alur; SELESAI tidak memiliki status lanjutan. */
    public Status berikutnya() {
        return this == SELESAI ? SELESAI : values()[ordinal() + 1];
    }
    @Override public String toString() { return label; }
}
