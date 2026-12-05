package ders.exception;

/** Exception dasar untuk seluruh kesalahan logika bisnis pada aplikasi DERS. */
public class DersException extends Exception {
    private static final long serialVersionUID = 1L;
    public DersException(String pesan) { super(pesan); }
}
