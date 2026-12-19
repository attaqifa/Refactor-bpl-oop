# SORTIK: Refactor ke Java OOP

Proyek akhir PBO. Aplikasi toko SORTIK dari proyek PBL (PHP) ditulis ulang menjadi program Java 17 berbasis terminal. Database PostgreSQL-nya tetap sama.

## Tim

| Nama | Modul |
|---|---|
| Bintang Aura Aprilian | Pengguna & Autentikasi (`auth`) |
| Averose Arthur | Data Master / Katalog (`catalog`) |
| Attaqi Fadhil Arifianto | Transaksi (`order`) |
| Hafidz Azki | Laporan & Keuangan (`report`) |

Class diagram: [docs/diagram/class-diagram-kelompok.png](docs/diagram/class-diagram-kelompok.png)

## Menjalankan

Butuh JDK 17 dan PostgreSQL.

1. Buat database, lalu jalankan `db/skema.sql`, semua file di `db/migrasi/` (urut tanggal), dan `db/seed.sql`.
2. Salin `backend-java/.env.example` menjadi `backend-java/.env`, lalu isi `DB_PASS`.
3. Dari folder `backend-java/`:

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

```powershell
java -cp "out;lib/*" id.ac.polinema.sortik.Main
```

Akun contoh (kata sandi `Sortik#2026`): `admin@sortik.id`, `staff@sortik.id`, `budi@sortik.id`.
