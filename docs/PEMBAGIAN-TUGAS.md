# Pembagian Tugas Refactor SORTIK ke OOP

| Nama | Modul | Branch | Tingkat kesulitan |
|---|---|---|---|
| **Bebe** | Pengguna & Autentikasi | `refactor/auth` | ⭐⭐⭐⭐ |
| **Fadhil** | Transaksi | `refactor/order` | ⭐⭐⭐⭐⭐ |
| **Arthur** | Data Master (Katalog) | `refactor/catalog` | ⭐⭐⭐ |
| **Hapidz** | Laporan & Keuangan | `refactor/report` | ⭐⭐ |

> Detail teknis lengkap ada di `ARAHAN-REFACTOR-OOP.md`. File ini versi ringkasnya: **siapa mengerjakan apa, dan urutannya.**

---

## Gambaran Besarnya Dulu

Tugas kita: **membuat ulang SORTIK sebagai program Java berbasis terminal (menu teks), dipecah menjadi class.** Hasil akhirnya 100% Java.
Database dan fitur tetap sama. Folder `backend/` dan `public/` yang lama hanya dibaca sebagai contekan fitur, lalu dihapus di akhir.

Alur satu aksi: **Pengguna → Menu → Service → Repository → Database.**

Teknologi: **Java 17 + JDBC (PostgreSQL)**, gaya sama seperti praktikum (Bank Mini di Pertemuan 11, `DBHelper` di Pertemuan 13). Tanpa Maven/framework; JAR ditaruh di `backend-java/lib/`. Proyek Java ada di folder `backend-java/`.

Pembagian jenis class:

| Jenis class | Tugasnya | Contoh |
|---|---|---|
| **Entity** | Wadah data saja | `Product`, `Order`, `User` |
| **Repository** | Tempat **semua SQL**. Berupa interface + implementasi JDBC | `ProductRepository` → `JdbcProductRepository` |
| **Service** | Tempat **aturan bisnis** | `OrderService` |
| **Menu** | Menampilkan pilihan, membaca ketikan (`Scanner`), mencetak hasil | `OrderMenu` |
| **Interface** | Daftar janji (apa yang bisa dilakukan), tanpa caranya | `ProductRepository` |

**Aturan emas:**
- ❌ Tidak boleh ada field `public`. Semua `private`/`protected`, diakses lewat getter/method.
- ❌ SQL hanya boleh ada di Repository. Menu tidak boleh menulis SQL atau menghitung aturan bisnis.
- ❌ Tidak boleh ada `if (jenis.equals(...))` atau `switch` untuk membedakan jenis. Gantinya pakai class turunan (polimorfisme).
- ✅ Fitur dan database **tidak berubah**. Semua fitur lama harus tetap bisa dipakai lewat menu terminal.

---

## Urutan Kerja Tim

```
Minggu 1  : Tahap 0 (bersama)  → proyek Java disiapkan, Core dibuat, interface disepakati
Minggu 1-2: Bebe duluan bikin class User (semua modul butuh ini)
Minggu 2-3: Arthur, Hapidz, Fadhil kerja paralel (pakai stub kalau modul teman belum jadi)
Minggu 4  : Gabung semua, tes, class diagram, latihan demo
```

### Tahap 0: Dikerjakan Bersama (WAJIB sebelum mulai)
1. ✅ ~~Masukkan kode SORTIK asli ke repo~~ (sudah ada; `backend/` dan `public/` = contekan fitur, dihapus di akhir).
2. **Siapkan proyek Java** di `backend-java/`: folder `lib/` (JAR `postgresql` dan `bcprov`) dan `Main.java` yang terhubung ke database lewat `.env` lalu menampilkan menu utama. Tambahkan `out/`, `build/`, `dist/`, `nbproject/private/` ke `.gitignore`.
3. **Buat package `core`** (class bersama, tidak dihitung nilai individu):
   - `Database`: membuka koneksi, seperti `DBHelper.getConnection()` di Pertemuan 13
   - `Env`: membaca `.env`
   - `AppException`: galat aturan bisnis (field `private` + getter), pesannya langsung ditampilkan ke pengguna
   - `ConsoleIO`: pembantu `Scanner` (baca teks, angka, ya/tidak, ulangi kalau salah ketik)
   - `Menu` (interface): `jalankan()`; `MainMenu` memilih modul sesuai peran pengguna
4. **Sepakati interface penghubung antar modul**, supaya bisa saling pakai stub:
   - `User` (abstract): dibuat Bebe, dipakai semua (pengguna yang sedang login disimpan di `Session`)
   - `ProductRepository` (interface): dibuat Arthur, dipakai Fadhil
   - `OrderRepository` (interface, bagian baca saja): dibuat Fadhil, dipakai Hapidz

> 💡 **Stub** = class pura-pura yang mengimplementasikan interface, isinya data palsu (misalnya `StubProductRepository implements ProductRepository`, simpan di package `stub` modulmu, isinya `ArrayList`/`LinkedHashMap` seperti `InMemoryAccountRepository` di Pertemuan 11).
> Gunanya: kamu bisa tes modulmu walaupun modul teman belum selesai. Panduan dosen juga bilang nilai individu **tidak dipotong** kalau modulmu jalan dengan stub.

---

## 👤 Bebe: Pengguna & Autentikasi

**Fitur yang dibuat:** login, daftar, keluar, `Session` (pengguna yang sedang login), batas salah login, lupa sandi + kirim email, kelola pengguna (admin), profil.
*Contekan:* `backend/src/auth.php`, `backend/src/password-reset.php`, bagian pengguna & profil di `backend/src/api/kelola.php`.

**Class yang dibuat:**
- `User` (abstract), turunannya `Pembeli`, `Staff`, `Admin` ⭐ *hierarki*
- `UserRepository` (interface) + `JdbcUserRepository`: semua SQL tabel `pengguna` dan `login_gagal`
- `AuthService`: login, daftar, batas percobaan
- `PasswordResetService`: lupa sandi
- `MailSender` (interface), implementasinya `ResendMailSender` dan `LogMailSender` ⭐ *interface*
- `AuthMenu` (login/daftar/lupa sandi), `UserMenu` (kelola pengguna & profil)

**Ide utamanya:**
Jangan menulis `if (role.equals("pembeli"))` di mana-mana. Setiap peran jadi class turunan `User` yang menjawab sendiri:
```java
user.bolehLihatSemuaPesanan();   // Pembeli: false, Staff/Admin: true
user.bolehKelolaPengguna();      // hanya Admin: true
```

**Demo OCP:** tambah class `FakeMailSender` baru tanpa mengubah `PasswordResetService`.

**⚠ Hati-hati:**
- Kerjakan **paling awal**, karena semua modul butuh `User` dan pengecekan login.
- Banyak bagian sensitif keamanan (hash password, batas percobaan). Aturannya jangan diubah.
- Tidak ada cookie. Pengguna yang login disimpan di objek `Session` selama program berjalan.
- Sandi di database berbentuk hash Argon2id. Pakai Argon2 dari Bouncy Castle (`bcprov-jdk18on.jar`) supaya akun yang sudah ada tetap bisa login.

**Tes (jalankan di terminal):** login 3 peran, daftar akun baru, salah password 5x (harus terkunci), lupa sandi, admin edit/hapus pengguna, edit profil.

---

## 👤 Fadhil: Transaksi

**Fitur yang dibuat:** keranjang, checkout, bayar, ubah status, batal, unggah bukti transfer, batal otomatis (`batalKedaluwarsa()` dipanggil saat aplikasi mulai dan setiap menu pesanan dibuka).
*Contekan:* `backend/src/api/pesanan.php`, `backend/src/api/keranjang.php`, `backend/cron/batal_kedaluwarsa.php`.

**Class yang dibuat:**
- `Order`, `OrderItem`, `CartItem`: entity
- `OrderRepository`, `CartRepository` (interface) + `JdbcOrderRepository`, `JdbcCartRepository`: semua SQL pesanan & keranjang
- `OrderService`: checkout, bayar, maju status, batal, batal otomatis
- `CartService`
- `PaymentMethod` (interface), implementasinya `TransferPayment` dan `KasirPayment` ⭐ *interface*
- `DeliveryMethod` (abstract), turunannya `AmbilDiToko` dan `AntarKeAlamat` ⭐ *hierarki*
- `OrderMenu`, `CartMenu`
- Unggah bukti transfer: pengguna mengetik lokasi berkas, program membaca dengan `Files.readAllBytes` lalu menyimpannya ke kolom BYTEA

**Ide utamanya:**
- Boleh unggah bukti atau tidak? Tanya objeknya: `payment.butuhBuktiTransfer()` (Transfer: `true`, Kasir: `false`)
- Berapa ongkirnya? `delivery.hitungOngkir(ongkirToko)` (Ambil di toko: 0, Antar: ongkir toko)
- `OrderService` menerima `PaymentMethod` dan repository lewat **constructor** (ini syarat DIP)

**Demo OCP:** tambah `QrisPayment` tanpa mengubah `OrderService`.
⚠ Kolom database `bayar` hanya menerima 2 nilai, jadi **tanya dosen dulu** apakah boleh menambah migrasi. Kalau tidak boleh, demo cukup lewat stub.

**⚠ Hati-hati (modul paling sulit):**
- **Jangan ubah urutan penguncian data** (`FOR UPDATE`): pengguna → keranjang → produk urut id. Ini yang mencegah stok minus kalau 2 orang checkout bersamaan.
- Satu checkout = satu transaksi DB, walaupun memakai beberapa repository. Di JDBC artinya semua repository harus memakai **`Connection` yang sama** (`setAutoCommit(false)` → `commit()`/`rollback()`).
- Butuh data produk dari Arthur. Pakai **stub `ProductRepository`** dulu.
- Aturan yang harus tetap sama: status hanya maju 1 tahap, harus lunas dulu, maksimal 3 pesanan belum bayar, batal otomatis setelah 2 hari.

**Tes:** tambah keranjang, checkout ambil & antar, unggah bukti, staff konfirmasi bayar, ubah status sampai Selesai, batal oleh pembeli/toko, tes rebutan stok: skrip Java kecil (`tests/`) yang memanggil `checkout` dari 2 thread bersamaan, stok tidak boleh minus.

---

## 👤 Arthur: Data Master (Katalog)

**Fitur yang dibuat:** produk, kategori, foto, denah rak, pengaturan toko, katalog publik, unggah gambar (lewat lokasi berkas) & simpan gambar ke folder `unduhan/`.
*Contekan:* bagian produk/kategori/foto/toko/rak di `backend/src/api/kelola.php`, serta `katalog.php`, `berkas.php`, `toko.php`.

**Class yang dibuat:**
- `Product`, `Category`, `Floor`, `Shelf`, `Area`: entity
- `ProductRepository`, `CategoryRepository`, `ShelfRepository`, `StoreRepository` (interface) + implementasi `Jdbc...`-nya
- `ProductService`, `FileService`
- `StoredFile` (abstract), turunannya `FotoProduk` dan `BuktiTransfer` ⭐ *hierarki*
- `PhotoSource` (interface), implementasinya `UploadedPhoto` dan `ExternalPhoto` ⭐ *interface*
- `ProductMenu`, `CategoryMenu`, `ShelfMenu`, `StoreMenu`

**Ide utamanya:**
- Siapa boleh melihat berkas? `file.bolehDilihat(user)`. Foto: semua boleh. Bukti transfer: hanya pemilik/staff/admin.
- Foto unggahan atau tautan luar? `photo.url()` dan `photo.bolehDihapus()` menjawab sendiri, tanpa cek teks alamat.
- Harga jual dihitung di `product.hargaJual()`.
- Berkas disimpan di kolom BYTEA, di JDBC pakai `setBytes()` / `getBytes()`.

**Demo OCP:** tambah jenis sumber foto atau jenis berkas baru tanpa mengubah `FileService`.

**⚠ Hati-hati:**
- **Pekerjaannya paling banyak**, walau tidak serumit transaksi. Mulai dari produk & kategori dulu, rak belakangan.
- Simpan denah rak cukup rumit karena mengunci tabel dan menolak hapus rak yang masih berisi barang.
- Logika `stokLama` di edit produk jangan sampai hilang (yang diterapkan hanya selisih stoknya).
- Fadhil butuh interface `ProductRepository` darimu, jadi **buat interface-nya duluan**.

**Tes:** tambah/edit/hapus produk dengan foto, tambah/hapus kategori, edit denah rak, pindah rak produk, pengaturan toko (logo, QRIS, rekening).

---

## 👤 Hapidz: Laporan & Keuangan

**Fitur yang dibuat:** CRUD pengeluaran, dan **hitungan laporan pindah dari JS tampilan ke Java** (pendapatan, piutang, laba, grafik 6 bulan, ekspor CSV), dicetak sebagai tabel teks di terminal.
*Contekan:* `backend/src/api/keuangan.php`, `public/assets/js/toko/keuangan.js`.

**Class yang dibuat:**
- `Expense`: entity pengeluaran
- `FinanceReport`: hasil ringkasan (pendapatan, piutang, pengeluaran, laba)
- `ExpenseRepository`, `FinanceRepository` (interface) + implementasi `Jdbc...`-nya (SQL baca pesanan lunas/belum lunas)
- `FinanceReportService`: tempat hitung-hitungannya
- `ReportExporter` (interface), implementasinya `TeksReportExporter` (tampil di terminal) dan `CsvReportExporter` (simpan ke berkas) ⭐ *interface*
- `TabularExporter` (abstract), turunannya `CsvReportExporter` dan `TsvReportExporter` ⭐ *hierarki*
- `ReportMenu`, `ExpenseMenu`

**Ide utamanya:**
- Menu laporan menawarkan format: tampil di layar atau simpan CSV.
- Format dipilih dari `Map<String, ReportExporter>`, **tanpa `switch (format)`**.
- Hitungan yang dulu ada di `keuangan.js` pindah ke `FinanceReportService`.

**Demo OCP:** tambah `TsvReportExporter` (atau format lain) tanpa mengubah `ReportMenu`.

**⚠ Hati-hati:**
- Fitur pengeluaran saja terlalu kecil, jadi **harus memindahkan hitungan dari JS** supaya syarat 3 class, hierarki, dan interface terpenuhi.
- Angka hasil Java harus **sama persis** dengan tampilan lama. Cocokkan sebelum dan sesudah.
- Butuh data pesanan dari Fadhil. Pakai **stub** dulu.
- Modul paling ringan, jadi kalau sudah selesai **bantu membuat Core dan class diagram kelompok**.

**Tes:** tambah/hapus pengeluaran, angka di kartu ringkasan sama dengan sebelum refactor, grafik 6 bulan, simpan CSV.

---

## ✅ Checklist Pribadi (semua orang)

- [ ] Minimal 3 class konkret di modulku
- [ ] Tidak ada field `public`
- [ ] 1 hierarki: 1 induk + 2 turunan, dipanggil tanpa `if`/`switch` jenis
- [ ] 1 interface + 2 class yang mengimplementasikan
- [ ] SQL hanya di Repository
- [ ] Minimal 1 dependensi masuk lewat constructor (tipe interface/abstract)
- [ ] Sudah latihan demo menambah 1 jenis baru (OCP)
- [ ] Class-ku benar-benar dipakai di aplikasi, bukan cuma ada
- [ ] Dokumen individu maks 2 halaman: class diagram modul + alasan desain
- [ ] **Paham kodeku sendiri**, karena tanya jawab bernilai 15 poin dan bisa disuruh mengubah kode langsung

## 📦 Tugas Bersama di Akhir
- Class diagram kelompok (PNG/PDF)
- Aplikasi bisa jalan utuh untuk demo
- Commit dan PR merata dari 4 orang (lihat aturan GitHub)
