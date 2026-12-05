package ders.service;

import ders.exception.PenyimpananException;
import ders.model.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Penyimpanan data ke database MariaDB melalui JDBC.
 * Tabel dibuat otomatis (CREATE TABLE IF NOT EXISTS) saat pertama kali terhubung.
 * Setiap simpan dijalankan dalam satu transaksi: jika gagal, seluruh perubahan dibatalkan (rollback).
 */
public class DatabaseRepository implements PenyimpananData {
    private static final String[] DDL = {
        """
        CREATE TABLE IF NOT EXISTS petugas (
          id VARCHAR(10) NOT NULL,
          nama VARCHAR(100) NOT NULL,
          keahlian ENUM('MEDIS','SAR','PEMADAM') NOT NULL,
          tersedia TINYINT(1) NOT NULL DEFAULT 1,
          PRIMARY KEY (id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""",
        """
        CREATE TABLE IF NOT EXISTS peralatan (
          nama VARCHAR(100) NOT NULL,
          urutan INT NOT NULL,
          stok_total INT NOT NULL,
          stok_tersedia INT NOT NULL,
          PRIMARY KEY (nama)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""",
        """
        CREATE TABLE IF NOT EXISTS lokasi_pengungsian (
          id INT NOT NULL,
          nama VARCHAR(100) NOT NULL,
          kapasitas INT NOT NULL,
          terisi INT NOT NULL DEFAULT 0,
          PRIMARY KEY (id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""",
        """
        CREATE TABLE IF NOT EXISTS laporan (
          id VARCHAR(10) NOT NULL,
          jenis ENUM('Banjir','Gempa','Longsor','Kebakaran') NOT NULL,
          lokasi VARCHAR(255) NOT NULL,
          jumlah_korban INT NOT NULL DEFAULT 0,
          keparahan ENUM('RINGAN','SEDANG','BERAT','KRITIS') NOT NULL,
          parameter_nilai DOUBLE NOT NULL DEFAULT 0,
          status ENUM('DILAPORKAN','DIVERIFIKASI','DITANGANI','SELESAI') NOT NULL DEFAULT 'DILAPORKAN',
          waktu DATETIME(3) NOT NULL,
          PRIMARY KEY (id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""",
        """
        CREATE TABLE IF NOT EXISTS penugasan_petugas (
          laporan_id VARCHAR(10) NOT NULL,
          petugas_id VARCHAR(10) NOT NULL,
          PRIMARY KEY (laporan_id, petugas_id),
          CONSTRAINT fk_pp_laporan FOREIGN KEY (laporan_id) REFERENCES laporan (id) ON DELETE CASCADE,
          CONSTRAINT fk_pp_petugas FOREIGN KEY (petugas_id) REFERENCES petugas (id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""",
        """
        CREATE TABLE IF NOT EXISTS penugasan_peralatan (
          laporan_id VARCHAR(10) NOT NULL,
          nama_peralatan VARCHAR(100) NOT NULL,
          jumlah INT NOT NULL,
          PRIMARY KEY (laporan_id, nama_peralatan),
          CONSTRAINT fk_pa_laporan FOREIGN KEY (laporan_id) REFERENCES laporan (id) ON DELETE CASCADE,
          CONSTRAINT fk_pa_peralatan FOREIGN KEY (nama_peralatan) REFERENCES peralatan (nama)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""",
        """
        CREATE TABLE IF NOT EXISTS pengaturan (
          kunci VARCHAR(50) NOT NULL,
          nilai VARCHAR(100) NOT NULL,
          PRIMARY KEY (kunci)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"""
    };

    private final String url;
    private final String user;
    private final String password;

    public DatabaseRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Membaca konfigurasi koneksi dari file properties; nilai bawaan dipakai jika file tidak ada. */
    public static DatabaseRepository dariFile(String namaFile) throws PenyimpananException {
        Properties p = new Properties();
        p.setProperty("db.url", "jdbc:mariadb://localhost:3306/ders_db");
        p.setProperty("db.user", "ders");
        p.setProperty("db.password", "ders123");
        File f = new File(namaFile);
        if (f.exists()) {
            try (InputStream in = new FileInputStream(f)) {
                p.load(in);
            } catch (IOException e) {
                throw new PenyimpananException("Gagal membaca file konfigurasi " + namaFile, e);
            }
        }
        return new DatabaseRepository(p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }

    @Override public String getNama() { return "MariaDB"; }

    private Connection buka() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static PenyimpananException bungkus(String aksi, SQLException e) {
        String pesan = e.getMessage() == null ? e.toString() : e.getMessage();
        if (pesan.contains("No suitable driver"))
            pesan += " -> pastikan file mariadb-java-client-*.jar ada di folder lib/ dan ikut classpath.";
        return new PenyimpananException(aksi + ": " + pesan, e);
    }

    // ------------------------------------------------------------ SIMPAN
    @Override public void simpan(Posko posko) throws PenyimpananException {
        try (Connection c = buka()) {
            simpan(c, posko);
        } catch (SQLException e) {
            throw bungkus("Gagal menyimpan data ke database", e);
        }
    }

    private void buatTabel(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            for (String sql : DDL) st.execute(sql);
        }
    }

    private void simpan(Connection c, Posko posko) throws SQLException {
        buatTabel(c);
        c.setAutoCommit(false);
        try {
            try (Statement st = c.createStatement()) {   // tabel anak dihapus lebih dahulu (foreign key)
                for (String t : new String[]{"penugasan_peralatan", "penugasan_petugas", "laporan",
                        "petugas", "peralatan", "lokasi_pengungsian", "pengaturan"})
                    st.executeUpdate("DELETE FROM " + t);
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO petugas (id, nama, keahlian, tersedia) VALUES (?, ?, ?, ?)")) {
                for (Petugas p : posko.getDaftarPetugas()) {
                    ps.setString(1, p.getId());
                    ps.setString(2, p.getNama());
                    ps.setString(3, p.getKeahlian());
                    ps.setBoolean(4, p.isTersedia());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO peralatan (nama, urutan, stok_total, stok_tersedia) VALUES (?, ?, ?, ?)")) {
                int urutan = 0;
                for (Peralatan a : posko.getDaftarPeralatan()) {
                    ps.setString(1, a.getNama());
                    ps.setInt(2, urutan++);
                    ps.setInt(3, a.getStokTotal());
                    ps.setInt(4, a.getStokTersedia());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO lokasi_pengungsian (id, nama, kapasitas, terisi) VALUES (?, ?, ?, ?)")) {
                int id = 1;
                for (LokasiPengungsian l : posko.getDaftarPengungsian()) {
                    ps.setInt(1, id++);
                    ps.setString(2, l.getNama());
                    ps.setInt(3, l.getKapasitas());
                    ps.setInt(4, l.getTerisi());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement pl = c.prepareStatement(
                    "INSERT INTO laporan (id, jenis, lokasi, jumlah_korban, keparahan, parameter_nilai, status, waktu) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
                 PreparedStatement pp = c.prepareStatement(
                    "INSERT INTO penugasan_petugas (laporan_id, petugas_id) VALUES (?, ?)");
                 PreparedStatement pa = c.prepareStatement(
                    "INSERT INTO penugasan_peralatan (laporan_id, nama_peralatan, jumlah) VALUES (?, ?, ?)")) {
                for (LaporanKejadian l : posko.getDaftarLaporan()) {
                    Bencana b = l.getBencana();
                    pl.setString(1, l.getId());
                    pl.setString(2, b.getJenis());
                    pl.setString(3, b.getLokasi());
                    pl.setInt(4, b.getJumlahKorban());
                    pl.setString(5, b.getKeparahan().name());
                    pl.setDouble(6, b.getParameter());
                    pl.setString(7, l.getStatus().name());
                    pl.setTimestamp(8, Timestamp.valueOf(l.getWaktu()));
                    pl.addBatch();
                    for (Petugas p : l.getPenugasan().getDaftarPetugas()) {
                        pp.setString(1, l.getId());
                        pp.setString(2, p.getId());
                        pp.addBatch();
                    }
                    for (Map.Entry<String, Integer> e : l.getPenugasan().getPeralatan().entrySet()) {
                        pa.setString(1, l.getId());
                        pa.setString(2, e.getKey());
                        pa.setInt(3, e.getValue());
                        pa.addBatch();
                    }
                }
                pl.executeBatch();   // laporan harus masuk sebelum tabel penugasan (foreign key)
                pp.executeBatch();
                pa.executeBatch();
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO pengaturan (kunci, nilai) VALUES (?, ?)")) {
                ps.setString(1, "counter_laporan");
                ps.setString(2, String.valueOf(posko.getCounterLaporan()));
                ps.addBatch();
                ps.setString(1, "counter_petugas");
                ps.setString(2, String.valueOf(posko.getCounterPetugas()));
                ps.addBatch();
                ps.executeBatch();
            }
            c.commit();
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
    }

    // ------------------------------------------------------------ MUAT
    @Override public Posko muat() throws PenyimpananException {
        try (Connection c = buka()) {
            buatTabel(c);
            Map<String, String> pengaturan = new HashMap<>();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT kunci, nilai FROM pengaturan")) {
                while (rs.next()) pengaturan.put(rs.getString(1), rs.getString(2));
            }
            if (!pengaturan.containsKey("counter_laporan")) {   // database masih kosong -> isi data awal
                Posko baru = new Posko();
                baru.isiDataAwal();
                simpan(c, baru);
                return baru;
            }

            Posko posko = new Posko();
            posko.pulihkanCounter(Integer.parseInt(pengaturan.get("counter_laporan")),
                Integer.parseInt(pengaturan.getOrDefault("counter_petugas", "0")));

            Map<String, Petugas> petugasById = new HashMap<>();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT id, nama, keahlian, tersedia FROM petugas ORDER BY LENGTH(id), id")) {
                while (rs.next()) {
                    Petugas p = Petugas.buat(rs.getString(1), rs.getString(2), rs.getString(3));
                    p.setTersedia(rs.getBoolean(4));
                    posko.pulihkanPetugas(p);
                    petugasById.put(p.getId(), p);
                }
            }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT nama, stok_total, stok_tersedia FROM peralatan ORDER BY urutan")) {
                while (rs.next())
                    posko.pulihkanPeralatan(new Peralatan(rs.getString(1), rs.getInt(2), rs.getInt(3)));
            }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT nama, kapasitas, terisi FROM lokasi_pengungsian ORDER BY id")) {
                while (rs.next())
                    posko.pulihkanPengungsian(new LokasiPengungsian(rs.getString(1), rs.getInt(2), rs.getInt(3)));
            }

            Map<String, LaporanKejadian> laporanById = new LinkedHashMap<>();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT id, jenis, lokasi, jumlah_korban, keparahan, parameter_nilai, status, waktu "
                     + "FROM laporan ORDER BY waktu, id")) {
                while (rs.next()) {
                    Bencana b;
                    try {
                        b = Bencana.buat(rs.getString(2), rs.getString(3), rs.getInt(4), rs.getDouble(6));
                    } catch (IllegalArgumentException e) {   // data lama yang tidak memenuhi validasi dilewati
                        System.err.println("Laporan " + rs.getString(1) + " dilewati: " + e.getMessage());
                        continue;
                    }
                    LocalDateTime waktu = rs.getTimestamp(8).toLocalDateTime();
                    LaporanKejadian l = new LaporanKejadian(rs.getString(1), b, waktu, Status.valueOf(rs.getString(7)));
                    posko.pulihkanLaporan(l);
                    laporanById.put(l.getId(), l);
                }
            }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT laporan_id, petugas_id FROM penugasan_petugas ORDER BY laporan_id, petugas_id")) {
                while (rs.next()) {
                    LaporanKejadian l = laporanById.get(rs.getString(1));
                    Petugas p = petugasById.get(rs.getString(2));
                    if (l != null && p != null) l.getPenugasan().tambahPetugas(p);
                }
            }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT laporan_id, nama_peralatan, jumlah FROM penugasan_peralatan")) {
                while (rs.next()) {
                    LaporanKejadian l = laporanById.get(rs.getString(1));
                    if (l != null) l.getPenugasan().tambahPeralatan(rs.getString(2), rs.getInt(3));
                }
            }
            return posko;
        } catch (SQLException e) {
            throw bungkus("Gagal memuat data dari database", e);
        }
    }
}
