# SORTIK: Refactor ke Java OOP

Proyek akhir PBO. Aplikasi toko SORTIK (dulu PHP + HTML/JS) ditulis ulang menjadi **program Java 17 berbasis terminal (menu teks)** dengan database PostgreSQL yang sama.

## Tim

| Nama | Modul | Branch |
|---|---|---|
| Bebe | Pengguna & Autentikasi | `refactor/auth` |
| Arthur | Data Master (Katalog) | `refactor/catalog` |
| Fadhil | Transaksi | `refactor/order` |
| Hapidz | Laporan & Keuangan | `refactor/report` |
| Bersama | Core (`Main`, `MainMenu`, `Database`, dst.) | `refactor/core` |

## Mulai Cepat

Butuh: JDK 17, PostgreSQL, Git. JAR (driver DB, Bouncy Castle) sudah ada di `backend-java/lib/`.

**1. Siapkan database.** Buat database kosong, lalu jalankan berurutan: `skema.sql` → semua file di `migrasi/` (urut tanggal) → `seed.sql`.

```powershell
psql -U postgres -d sortik_dev -f backend/db/skema.sql
```

**2. Buat file `.env`** dari contohnya, lalu isi `DB_PASS` (jangan pernah di-commit).

```powershell
Copy-Item backend-java/.env.example backend-java/.env
```

**3. Jalankan.** Perintah kompilasi dan jalan ada di [backend-java/README.md](backend-java/README.md).

## Dokumentasi

Baca urut dari atas. Tiap file punya satu tugas, tidak saling mengulang.

| File | Isinya | Kapan dibaca |
|---|---|---|
| [04-ATURAN-GITHUB](docs/04-ATURAN-GITHUB.md) | Branch, commit, PR, conflict | **Sebelum commit pertama** |
| [01-PANDUAN-TEKNIS](docs/01-PANDUAN-TEKNIS.md) | Konsep, teknologi, aturan kode, syarat nilai | Sekali di awal |
| [02-PEMBAGIAN-TUGAS](docs/02-PEMBAGIAN-TUGAS.md) | Siapa mengerjakan apa, class per modul, checklist | Saat mulai modulmu |
| [03-TIMELINE](docs/03-TIMELINE.md) | Urutan langkah dan titik temu antar teman | Tiap selesai satu langkah |
| [backend-java/README](backend-java/README.md) | Struktur folder kode, cara kompilasi dan jalan | Saat ngoding |

## Isi Repo

```
backend-java/   proyek Java baru (kerjakan di sini)
docs/           dokumen tim
backend/        PHP lama, hanya dibaca sebagai contekan fitur (dihapus di akhir)
public/         HTML + JS lama, hanya dibaca (dihapus di akhir)
```
