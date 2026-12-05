-- Skema database DERS (Disaster Emergency Response System)
-- Opsional: aplikasi membuat tabel ini otomatis saat pertama kali terhubung.
-- Jalankan file ini di phpMyAdmin (tab SQL) bila ingin membuatnya manual.

CREATE DATABASE IF NOT EXISTS ders_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ders_db;

CREATE TABLE IF NOT EXISTS petugas (
  id VARCHAR(10) NOT NULL,
  nama VARCHAR(100) NOT NULL,
  keahlian ENUM('MEDIS','SAR','PEMADAM') NOT NULL,
  tersedia TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS peralatan (
  nama VARCHAR(100) NOT NULL,
  urutan INT NOT NULL,
  stok_total INT NOT NULL,
  stok_tersedia INT NOT NULL,
  PRIMARY KEY (nama)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS lokasi_pengungsian (
  id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  kapasitas INT NOT NULL,
  terisi INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS penugasan_petugas (
  laporan_id VARCHAR(10) NOT NULL,
  petugas_id VARCHAR(10) NOT NULL,
  PRIMARY KEY (laporan_id, petugas_id),
  CONSTRAINT fk_pp_laporan FOREIGN KEY (laporan_id) REFERENCES laporan (id) ON DELETE CASCADE,
  CONSTRAINT fk_pp_petugas FOREIGN KEY (petugas_id) REFERENCES petugas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS penugasan_peralatan (
  laporan_id VARCHAR(10) NOT NULL,
  nama_peralatan VARCHAR(100) NOT NULL,
  jumlah INT NOT NULL,
  PRIMARY KEY (laporan_id, nama_peralatan),
  CONSTRAINT fk_pa_laporan FOREIGN KEY (laporan_id) REFERENCES laporan (id) ON DELETE CASCADE,
  CONSTRAINT fk_pa_peralatan FOREIGN KEY (nama_peralatan) REFERENCES peralatan (nama)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pengaturan (
  kunci VARCHAR(50) NOT NULL,
  nilai VARCHAR(100) NOT NULL,
  PRIMARY KEY (kunci)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
