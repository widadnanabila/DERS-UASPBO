package ders.service;

import ders.exception.PenyimpananException;
import java.io.*;

/** Penyimpanan cadangan berbasis file (serialisasi objek Java), dipakai bila database tidak tersedia. */
public class FileRepository implements PenyimpananData {
    private final File file;

    public FileRepository(String namaFile) { this.file = new File(namaFile); }

    @Override public String getNama() { return "File lokal"; }

    @Override public void simpan(Posko posko) throws PenyimpananException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(posko);
        } catch (IOException e) {
            throw new PenyimpananException("Gagal menyimpan ke file " + file.getName() + ": " + e.getMessage(), e);
        }
    }

    /** Memuat data tersimpan; jika belum ada atau rusak, dibuat data awal. */
    @Override public Posko muat() {
        if (file.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                return (Posko) in.readObject();
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.err.println("Data tersimpan tidak dapat dibaca, memakai data awal: " + e.getMessage());
            }
        }
        Posko baru = new Posko();
        baru.isiDataAwal();
        return baru;
    }
}
