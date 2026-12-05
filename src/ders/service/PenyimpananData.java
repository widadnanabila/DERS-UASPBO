package ders.service;

import ders.exception.PenyimpananException;

/** ABSTRACTION: kontrak penyimpanan data; dapat diimplementasikan oleh file maupun database. */
public interface PenyimpananData {
    void simpan(Posko posko) throws PenyimpananException;
    Posko muat() throws PenyimpananException;
    /** Nama media penyimpanan, ditampilkan pada judul jendela. */
    String getNama();
}
