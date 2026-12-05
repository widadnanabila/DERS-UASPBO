package ders.exception;

/** Dilempar ketika petugas/peralatan tidak tersedia atau tidak sesuai kebutuhan. */
public class SumberDayaTidakTersediaException extends DersException {
    private static final long serialVersionUID = 1L;
    public SumberDayaTidakTersediaException(String pesan) { super(pesan); }
}
