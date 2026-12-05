# Panduan Database MariaDB + phpMyAdmin (Linux Mint)

## 1. Install paket
```bash
sudo apt update
sudo apt install default-jdk mariadb-server
sudo systemctl enable --now mariadb
```

## 2. Install phpMyAdmin
```bash
sudo apt install apache2 php libapache2-mod-php php-mysql php-mbstring phpmyadmin
```
Saat instalasi:
- Pilih web server **apache2** (tekan **Spasi** untuk menandai tanda `*`, lalu Enter).
- "Configure database for phpmyadmin with dbconfig-common?" -> **Yes**, lalu isi password sesuai keinginan.

Lalu: `sudo systemctl restart apache2`. Buka **http://localhost/phpmyadmin**.

Jika halaman 404:
```bash
sudo ln -s /etc/phpmyadmin/apache.conf /etc/apache2/conf-available/phpmyadmin.conf
sudo a2enconf phpmyadmin
sudo systemctl restart apache2
```

## 3. Buat database dan user untuk DERS
```bash
sudo mariadb
```
```sql
CREATE DATABASE ders_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ders'@'localhost' IDENTIFIED BY 'ders123';
GRANT ALL PRIVILEGES ON ders_db.* TO 'ders'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```
Login phpMyAdmin dengan user `ders` / password `ders123` (login `root` biasanya ditolak di MariaDB
bawaan Linux karena memakai autentikasi socket; gunakan user di atas).
Jika Anda mengganti password, samakan di file `db.properties`.

## 4. Pasang driver JDBC
```bash
cd lib
wget https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.5.11/mariadb-java-client-3.5.11.jar
cd ..
```
(atau unduh manual dari https://mariadb.com/downloads/connectors/ dan taruh di folder `lib/`)

## 5. Jalankan aplikasi
```bash
./build-dan-jalankan.sh
```
Judul jendela harus menampilkan **[penyimpanan: MariaDB]**. Pada startup pertama, tabel dibuat otomatis
dan diisi data awal. Buka phpMyAdmin -> database `ders_db` untuk melihat tabelnya
(tabel juga dapat dibuat manual dengan mengimpor `schema.sql` lewat tab SQL).

Pada **VS Code**: setelah jar masuk ke `lib/`, tekan `Ctrl+Shift+P` -> *Java: Clean Java Language Server
Workspace* -> Restart, lalu Run `Main.java`. Pastikan folder yang dibuka adalah folder proyek
(agar `db.properties` terbaca).

## Struktur tabel (untuk BAB III - rancangan penyimpanan data)
| Tabel | Isi | Kunci |
|---|---|---|
| `laporan` | Data kejadian: jenis, lokasi, korban, keparahan, parameter, status, waktu | PK `id` |
| `petugas` | Petugas dan status ketersediaan | PK `id` |
| `peralatan` | Stok total dan stok tersedia | PK `nama` |
| `lokasi_pengungsian` | Kapasitas dan jumlah terisi | PK `id` |
| `penugasan_petugas` | Relasi laporan - petugas | FK ke `laporan` (CASCADE) dan `petugas` |
| `penugasan_peralatan` | Relasi laporan - peralatan + jumlah | FK ke `laporan` (CASCADE) dan `peralatan` |
| `pengaturan` | Penghitung nomor laporan/petugas (agar nomor tidak dipakai ulang) | PK `kunci` |

Setiap perubahan di aplikasi disimpan dalam satu **transaksi**; jika gagal, perubahan dibatalkan (rollback).
Menghapus laporan di aplikasi ikut menghapus baris penugasannya (ON DELETE CASCADE).

## Jika ada masalah
| Pesan | Penyebab / solusi |
|---|---|
| `Access denied for user` | User/password di `db.properties` tidak sama dengan yang dibuat di langkah 3 |
| `Connection refused` / `Communications link failure` | MariaDB belum jalan: `sudo systemctl start mariadb` |
| `Unknown database 'ders_db'` | Database belum dibuat (langkah 3) |
| `No suitable driver` | File jar belum ada di `lib/` atau tidak masuk classpath (langkah 4) |

Bila database tidak dapat dihubungi, aplikasi menampilkan peringatan lalu berjalan dengan penyimpanan
file lokal (`ders-data.ser`) sebagai cadangan; judul jendela akan menampilkan **[penyimpanan: File lokal]**.
