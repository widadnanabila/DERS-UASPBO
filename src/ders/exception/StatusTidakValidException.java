package ders.exception;

/** Dilempar ketika perpindahan status laporan melanggar alur penanganan. */
public class StatusTidakValidException extends DersException {
    private static final long serialVersionUID = 1L;
    public StatusTidakValidException(String pesan) { super(pesan); }
}
