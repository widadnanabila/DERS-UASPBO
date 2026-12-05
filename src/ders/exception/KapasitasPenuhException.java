package ders.exception;

/** Dilempar ketika lokasi pengungsian tidak mampu menampung pengungsi tambahan. */
public class KapasitasPenuhException extends DersException {
    private static final long serialVersionUID = 1L;
    public KapasitasPenuhException(String pesan) { super(pesan); }
}
