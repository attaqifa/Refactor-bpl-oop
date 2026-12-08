# Timeline Pengerjaan SORTIK Java

> **Apa** yang dibuat ada di [02-PEMBAGIAN-TUGAS](02-PEMBAGIAN-TUGAS.md). File ini menjawab **urutannya**: langkah mana dulu, kapan boleh lanjut, dan kapan harus menunggu teman.
>
> Tanggal kumpul belum pasti, jadi patokannya **fase**, bukan minggu. Target: **semua selesai dalam 1-2 minggu.**
> Pindah langkah begitu syarat "selesai kalau" terpenuhi, tidak perlu menunggu jadwal.

## Cara Membaca

| Tanda | Artinya |
|---|---|
| `B3`, `A2`, `F5`, `H4` | Kode langkah: **B**ebe, **A**rthur, **F**adhil, **H**apidz. Kerjakan urut dari angka kecil |
| 📤 | Buat **PR** setelah langkah ini (minta 1 teman review) |
| 🔔 | **Kabari grup**: ada teman yang menunggu langkah ini |
| ⏸ | **Tunggu** teman dulu (lihat tabel Titik Temu) |
| ⭐ | Bahan nilai OOP (hierarki / interface) |
| Ukuran | Kira-kira beratnya: kecil (< 2 jam), sedang (setengah hari), besar (1 hari) |

---

## Peta Besar

```
FASE 0  Persiapan bersama (1-2 hari)
        Core lengkap + database di tiap laptop + interface penghubung
        ─────────────────────────────────────────────────────────────
FASE 1  Semua jalan BERSAMAAN, pakai stub
        Bebe   B1 → B8   (auth)
        Arthur A1 → A5   (katalog)
        Fadhil F1 → F9   (transaksi)
        Hapidz H1 → H8   (laporan)
        Titik temu: TT1 (login jadi), TT2 (produk jadi), TT3 (berkas jadi)
        ─────────────────────────────────────────────────────────────
FASE 2  Gabung → uji alur demo → bersih-bersih → diagram → latihan demo
```

---

## FASE 0: Persiapan Bersama

Kerjakan urut. Fase 1 **baru boleh mulai** kalau semua kotak sudah dicentang.

| # | Kerjakan | Siapa | Status |
|---|---|---|---|
| 0.1 | Struktur folder `backend-java/`, `postgresql.jar`, Core (`Env`, `Database`, `AppException`, `ConsoleIO`, `Menu`, `MainMenu`, `Main`) | bersama | ✅ |
| 0.2 | Tambah `bcprov-jdk18on.jar` ke `lib/` | siapa saja | ✅ |
| 0.3 | `MainMenu` juga menangkap `Exception` → cetak `"Terjadi kesalahan."` | siapa saja | ✅ |
| 0.4 | Buat `backend-java/.env.example` berisi `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS` (tanpa password asli) | siapa saja | ✅ |
| 0.5 | PR `refactor/core` → `main` | bersama | ✅ |
| 0.6 | **Tiap orang:** pasang PostgreSQL, jalankan `skema.sql` → file di `migrasi/` → `seed.sql` (semua di `backend/db/`), salin `.env.example` jadi `.env`, program jalan menampilkan menu kosong. Langkah lengkap: [README](../README.md#mulai-cepat) | semua | ⬜ |
| 0.7 | **Bebe:** tulis kerangka `User` (abstract, method saja) + `Session` → PR | Bebe | ⬜ |
| 0.8 | **Arthur:** tulis `Product` (entity) + `ProductRepository` (interface, method saja) → PR | Arthur | ⬜ |
| 0.9 | Semua `git merge main` ke branch masing-masing | semua | ⬜ |

✅ **Fase 0 selesai kalau:** di laptop semua orang program jalan, terhubung ke database, dan `User`, `Session`, `ProductRepository` sudah ada di branch masing-masing.

---

## Pola Satu Fitur (berlaku untuk semua langkah Fase 1)

```
Entity → Interface repo → (Stub kalau perlu) → Service → Menu → daftarkan di Main.java
       → jalankan & coba → Jdbc repo (kalau tadi pakai stub) → commit
```

> 💡 Stub dulu, JDBC belakangan: alur Menu → Service bisa dicoba tanpa pusing SQL.
> Nanti cukup ganti `new StubXxx()` jadi `new JdbcXxx()` di `Main.java`, Service tidak berubah (inilah DIP).

Commit setiap selesai 1 langkah. Jangan menumpuk.

---

## FASE 1: Bebe (`refactor/auth`) ⭐ prioritas, ditunggu semua

| Kode | Kerjakan | Selesai kalau | Ukuran |
|---|---|---|---|
| B1 | `Pembeli`, `Staff`, `Admin` (turunan `User`) + `UserFactory` ⭐ hierarki | objek yang tepat dibuat dari teks `role` | kecil |
| B2 | `UserRepository` + `JdbcUserRepository` (cari per email, simpan) | data akun seed bisa dibaca | sedang |
| B3 | `AuthService.login()` (Argon2 Bouncy Castle) + `AuthMenu`; `Main` minta login dulu sebelum `MainMenu` | 3 akun seed (pembeli, staff, admin) bisa login 📤 🔔 **TT1** | besar |
| B4 | Daftar akun baru | akun baru bisa login | kecil |
| B5 | Batas salah login 5x (tabel `login_gagal`) | salah 5x → terkunci 📤 | sedang |
| B6 | `MailSender` + `LogMailSender`, `FileMailSender` ⭐ interface | dua-duanya bisa "mengirim" pesan | kecil |
| B7 | `PasswordResetService` + menu lupa sandi | token tercetak, sandi bisa diganti 📤 | sedang |
| B8 | `UserMenu` (admin): lihat, ubah peran, hapus pengguna | hanya admin yang bisa membuka 📤 | sedang |

---

## FASE 1: Arthur (`refactor/catalog`)

| Kode | Kerjakan | Selesai kalau | Ukuran |
|---|---|---|---|
| A1 | `Category`, lengkapi `Product` (`hargaJual()`), `JdbcProductRepository`, `JdbcCategoryRepository` | daftar produk seed tampil | sedang |
| A2 | `ProductService` + `ProductMenu` (lihat, tambah, edit dengan `stokLama`, hapus) + `CategoryMenu` | CRUD produk & kategori jalan 📤 🔔 **TT2** | besar |
| A3 | `Store` + `StoreRepository` + `StoreMenu` (ubah ongkir, tampilkan rekening) | ongkir bisa diubah 📤 | kecil |
| A4 | `StoredFile` + `FotoProduk`, `BuktiTransfer` + `FileService` (simpan ke tabel `berkas`, ambil ke folder `unduhan/`) ⭐ hierarki | berkas bisa disimpan & diunduh 🔔 **TT3** | sedang |
| A5 | `PhotoSource` + `UploadedPhoto`, `ExternalPhoto`; 1 foto per produk di `ProductMenu` ⭐ interface | foto unggahan & tautan sama-sama bisa 📤 | sedang |

---

## FASE 1: Fadhil (`refactor/order`) ⭐ paling sulit

| Kode | Kerjakan | Selesai kalau | Ukuran |
|---|---|---|---|
| F1 | `StubProductRepository` + `StubUser` (sambil menunggu TT1 & TT2) | stub mengembalikan data palsu | kecil |
| F2 | `CartItem`, `CartRepository` + `JdbcCartRepository`, `CartService`, `CartMenu` | tambah/ubah/hapus isi keranjang 📤 | sedang |
| F3 | `PaymentMethod` + `TransferPayment`, `KasirPayment` ⭐ interface | `butuhBuktiTransfer()` benar | kecil |
| F4 | `DeliveryMethod` + `AmbilDiToko`, `AntarKeAlamat` ⭐ hierarki | `hitungOngkir()` benar | kecil |
| F5 | `Order`, `OrderItem`, `OrderRepository` + `JdbcOrderRepository`, `OrderService.checkout()` (1 transaksi, `FOR UPDATE`) | checkout ambil & antar, stok berkurang 📤 | **besar** |
| F6 | `OrderMenu`: lihat pesanan (`user.bolehLihatSemuaPesanan()`), konfirmasi bayar, maju status, batal | status sampai Selesai, batal jalan 📤 | besar |
| F7 | `batalKedaluwarsa()` dipanggil saat mulai & saat buka menu pesanan | pesanan lama otomatis batal | kecil |
| F8 | ⏸ tunggu **TT3** → unggah bukti transfer lewat `FileService` | bukti tersimpan, staff bisa unduh 📤 | sedang |
| F9 | *Opsional:* tes rebutan stok (2 thread checkout bersamaan) | stok tidak minus | sedang |

---

## FASE 1: Hapidz (`refactor/report`) ⭐ tidak menunggu siapa pun

| Kode | Kerjakan | Selesai kalau | Ukuran |
|---|---|---|---|
| H1 | **Kunci jawaban:** hitung pendapatan, piutang, pengeluaran, laba dari data seed (query di psql, ikuti rumus `keuangan.js`) | angka dicatat | kecil |
| H2 | `Expense`, `ExpenseRepository` + `JdbcExpenseRepository`, `ExpenseMenu` (tambah, lihat, hapus) | pengeluaran bisa dikelola 📤 | sedang |
| H3 | `FinanceRepository` + `JdbcFinanceRepository` (baca `pesanan` & `pengeluaran`) | data mentah terbaca | sedang |
| H4 | `FinanceReport` + `FinanceReportService` (pindahan hitungan `keuangan.js`) | angka **sama** dengan H1 | sedang |
| H5 | `ReportExporter` + `TeksReportExporter`, `CsvReportExporter` ⭐ interface | laporan tampil & tersimpan CSV | kecil |
| H6 | `TabularExporter` + `CsvReportExporter`, `TsvReportExporter` ⭐ hierarki | CSV & TSV berbagi kode induk | kecil |
| H7 | `ReportMenu`: pilih format dari `Map` (tanpa `switch`) + tabel per bulan | semua format jalan dari menu 📤 | sedang |
| H8 | Selesai duluan → mulai draf class diagram kelompok | draf ada | sedang |

---

## Titik Temu (saat stub diganti yang asli)

| Kode | Terjadi saat | Yang harus dilakukan | Siapa |
|---|---|---|---|
| **TT1** | Bebe selesai B3 (login jadi) | `git merge main`, hapus `StubUser`, pakai `Session` asli | Arthur, Fadhil, Hapidz |
| **TT2** | Arthur selesai A2 (produk jadi) | ganti `StubProductRepository` → `JdbcProductRepository` di `Main.java` | Fadhil |
| **TT3** | Arthur selesai A4 (`FileService` jadi) | mulai F8 (unggah bukti) | Fadhil |

> Kalau titik temu terlambat, **jangan berhenti**: lanjutkan langkah berikutnya yang tidak bergantung, tetap pakai stub.
> `Main.java` diubah semua orang, jadi cukup **tambah baris**, jangan merapikan baris milik teman (mengurangi conflict).

---

## FASE 2: Gabung & Demo (bersama)

Kerjakan urut:

| # | Kerjakan | Siapa | Selesai kalau |
|---|---|---|---|
| 2.1 | Semua PR terakhir masuk `main`, semua `git merge main` | semua | tidak ada PR terbuka |
| 2.2 | `Main.java`: semua `Stub...` diganti `Jdbc...` | 1 orang, lewat PR | `grep Stub Main.java` kosong (kecuali demo OCP) |
| 2.3 | `MainMenu` hanya menampilkan menu yang boleh dibuka peran yang login (`user.bolehXxx()`) | Bebe + Hapidz | pembeli tidak melihat menu admin |
| 2.4 | Uji **alur demo** dengan 3 akun: login → lihat produk → keranjang → checkout → bayar → ubah status → laporan | semua | alur jalan tanpa error |
| 2.5 | Perbaiki bug dari 2.4 (pemilik modul yang memperbaiki) | pemilik modul | 2.4 diulang, lolos |
| 2.6 | **Pindahkan dulu** `backend/db/` (skema, migrasi, seed) ke `db/`, lalu hapus folder `backend/` dan `public/` lama. Perbarui path di README root | 1 orang, lewat PR | repo hanya berisi Java + `db/` + docs |
| 2.7 | Class diagram kelompok + dokumen individu (maks 2 halaman) | semua | file PNG/PDF ada |
| 2.8 | Latihan demo OCP: `FakeMailSender`, `QrisPayment`, `HtmlPrintExporter`, sumber foto baru | masing-masing | bisa menambah class baru < 5 menit |
| 2.9 | Latihan tanya jawab: saling tanya "kenapa class ini begini?" | semua | bisa menjawab tanpa lihat catatan |

---

## Cek Tiap 2-3 Hari (tiap orang)

- [ ] Ada commit baru sejak cek terakhir
- [ ] Langkah yang dikerjakan sudah dicoba jalan di terminal
- [ ] Kalau ada 🔔 di langkahku yang sudah selesai, grup sudah dikabari
- [ ] Bisa menjelaskan kode sendiri tanpa lihat catatan
