# DERS - Disaster Emergency Response System
UAS Pemrograman Berorientasi Objek 2026 - Tema D05

## Anggota Kelompok
- Widad Nabila Arianto [257006111007]
- Aulia Nur Majid [257006111029]

Aplikasi desktop (Java Swing) untuk mengelola laporan kejadian bencana, prioritas,
alokasi petugas & peralatan, lokasi pengungsian, dan pemantauan status penanganan.

## Menjalankan
Prasyarat: JDK 11+ (diuji Java 21), MariaDB, dan driver JDBC di folder `lib/`.
Langkah lengkap (Linux Mint, MariaDB, phpMyAdmin): lihat **PANDUAN_DATABASE.md**.
- Linux/macOS: `./build-dan-jalankan.sh`
- Windows: `build-dan-jalankan.bat`
- Pengujian logika bisnis (26 skenario, tanpa database): `./jalankan-pengujian.sh`

Koneksi diatur di `db.properties`. Jika database tidak dapat dihubungi, aplikasi memakai file
`ders-data.ser` sebagai cadangan.

## Struktur
| Paket | Isi |
|---|---|
| `ders.model` | Bencana (abstract) + Banjir/Gempa/Longsor/Kebakaran, Petugas (abstract) + Medis/SAR/Pemadam, LaporanKejadian, Penugasan, Peralatan, LokasiPengungsian, enum Status & Keparahan |
| `ders.exception` | DersException, KapasitasPenuhException, SumberDayaTidakTersediaException, StatusTidakValidException, PenyimpananException |
| `ders.service` | Posko (logika bisnis), PenyimpananData (interface), DatabaseRepository (MariaDB/JDBC), FileRepository (cadangan) |
| `ders.ui` | MainFrame, MainPanel (Swing) |
| `ders.test` | SkenarioUji |

## Penerapan konsep PBO
| Konsep | Lokasi |
|---|---|
| Class & Object | Seluruh paket `ders.model` |
| Constructor | Semua kelas model (dengan validasi input) |
| Encapsulation | Atribut `private`, akses via getter/setter terkontrol (mis. `Peralatan.ambil()`, `LokasiPengungsian.tambahPengungsi()`) |
| Inheritance | `Banjir/Gempa/Longsor/Kebakaran extends Bencana`; `PetugasMedis/SAR/Pemadam extends Petugas`; exception turunan `DersException` |
| Polymorphism | `Bencana.hitungPrioritas()`, `getPeralatanDisarankan()`, `Petugas.getTugas()` di-override tiap subclass; `PenyimpananData` dapat berupa database atau file |
| Abstraction | `abstract class Bencana`, `abstract class Petugas`, `interface PenyimpananData` |
| Association | `LaporanKejadian` - `Bencana` |
| Aggregation | `Posko` - `Petugas`, `Peralatan`, `LokasiPengungsian` |
| Composition | `LaporanKejadian` memiliki `Penugasan` (dibuat di dalam constructor) |
| Exception Handling | 3 exception kustom + penanganan terpusat di `MainPanel.jalankan()` |
| Collection | `ArrayList`, `LinkedHashMap`, `PriorityQueue` (antrean prioritas), `TreeMap`, `EnumMap` |
| Logika bisnis | Skor prioritas 0-100, alokasi otomatis, best-fit pengungsian, alur status |

## Rumus prioritas
`skor = bobot_keparahan x 15 + min(korban,100) x 0,3 + bonus_jenis` (dibatasi 0-100)

Bonus jenis (maks. 10): Banjir = tinggi air(cm)/10; Gempa = magnitudo x 1,5;
Longsor = volume(m3)/100; Kebakaran = bangunan terbakar x 2.

Jumlah petugas otomatis: skor >=75 -> 4, >=50 -> 3, >=25 -> 2, selain itu 1.
