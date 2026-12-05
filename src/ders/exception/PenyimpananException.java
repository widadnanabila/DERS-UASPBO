package ders.exception;

/** Dilempar ketika data gagal disimpan ke atau dimuat dari media penyimpanan (file/database). */
public class PenyimpananException extends Exception {
    private static final long serialVersionUID = 1L;
    public PenyimpananException(String pesan, Throwable penyebab) { super(pesan, penyebab); }
    public PenyimpananException(String pesan) { super(pesan); }
}
