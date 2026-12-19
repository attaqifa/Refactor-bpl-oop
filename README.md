# SORTIK: Refactor ke Java OOP

Proyek akhir PBO. Aplikasi toko SORTIK yang dulu dibuat dengan PHP + HTML/JS (proyek PBL) ditulis ulang menjadi **program Java 17 berbasis terminal (menu teks)**. Database PostgreSQL-nya tetap sama.

Ini refactor sebagian: yang dipindah ke Java hanya fitur yang dipakai di alur demo. Fitur lain dari aplikasi PBL tidak ikut (daftarnya di [02-PEMBAGIAN-TUGAS](docs/02-PEMBAGIAN-TUGAS.md#fitur-yang-tidak-ikut)). Kode PHP dan HTML lama sudah dihapus dari repo, tapi masih bisa dilihat di riwayat Git.

## Tim

| Nama | Modul | Package |
|---|---|---|
| Bintang Aura Aprilian | Pengguna & Autentikasi | `auth` |
| Averose Arthur | Data Master (Katalog) | `catalog` |
| Attaqi Fadhil Arifianto | Transaksi | `order` |
| Hafidz Azki | Laporan & Keuangan | `report` |
| Bersama | Core (`Main`, `MainMenu`, `Database`, dst.) | `core` |

## Alur demo

```
login → lihat produk → keranjang → checkout → konfirmasi bayar → majukan status → laporan keuangan
```

Akun contoh dari `db/seed.sql` (kata sandi semua akun: `Sortik#2026`):

| Peran | Email |
|---|---|
| Admin | `admin@sortik.id` |
| Staff | `staff@sortik.id` |
| Pembeli | `budi@sortik.id`, `sari@sortik.id` |

## Mulai cepat

Butuh JDK 17, PostgreSQL, dan Git. JAR yang dipakai (driver PostgreSQL dan Bouncy Castle) sudah ada di `backend-java/lib/`.

**1. Siapkan database.** Buat database kosong, lalu jalankan berurutan: `db/skema.sql`, semua file di `db/migrasi/` (urut tanggal), lalu `db/seed.sql`.

```powershell
psql -U postgres -d sortik_dev -f db/skema.sql
```

**2. Buat file `.env`** dari contohnya, lalu isi `DB_PASS`. File ini jangan di-commit.

```powershell
Copy-Item backend-java/.env.example backend-java/.env
```

**3. Kompilasi dan jalankan** dari folder `backend-java/`:

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

```powershell
java -cp "out;lib/*" id.ac.polinema.sortik.Main
```

## Dokumentasi

| File | Isinya |
|---|---|
| [01-PANDUAN-TEKNIS](docs/01-PANDUAN-TEKNIS.md) | Konsep berlapis, teknologi, aturan kode |
| [02-PEMBAGIAN-TUGAS](docs/02-PEMBAGIAN-TUGAS.md) | Isi tiap modul di kode final, fitur yang tidak ikut, demo OCP |
| [03-TIMELINE](docs/03-TIMELINE.md) | Urutan kerja dan status terakhir |
| [04-ATURAN-GITHUB](docs/04-ATURAN-GITHUB.md) | Branch, commit, PR |
| [ARTHUR-KATALOG](docs/ARTHUR-KATALOG.md) | Rancangan modul Katalog |
| [backend-java/README](backend-java/README.md) | Struktur folder kode |
| [Class diagram kelompok](docs/diagram/class-diagram-kelompok.png) | Semua modul dalam satu gambar |

## Isi repo

```
backend-java/   kode Java (program utama)
db/             skema, migrasi, dan data contoh PostgreSQL
docs/           dokumen tim dan class diagram
```
