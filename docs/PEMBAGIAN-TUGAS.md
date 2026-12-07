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

Sekarang kode backend SORTIK berupa **kumpulan fungsi**. Satu fungsi mengerjakan semuanya sekaligus: cek input, jalankan SQL, lalu kirim JSON.

Tugas kita adalah **memecahnya menjadi class**, dengan pembagian tugas seperti ini:

| Jenis class | Tugasnya | Contoh |
|---|---|---|
| **Entity** | Menyimpan data saja | `Product`, `Order`, `User` |
| **Repository** | Tempat **semua SQL** | `ProductRepository` |
| **Service** | Tempat **logika/aturan** | `OrderService` |
| **Controller** | Menerima request dan mengirim JSON | `OrderController` |

**Aturan emas:**
- ❌ Tidak boleh ada properti `public`. Semua `private`/`protected`.
- ❌ SQL hanya boleh ada di Repository.
- ❌ Tidak boleh ada `if ($jenis === ...)` untuk membedakan jenis. Gantinya pakai class turunan (polimorfisme).
- ✅ Fitur dan database **tidak berubah**. Hasil JSON API harus **sama persis** dengan sebelumnya, supaya frontend tetap jalan.

---

## Urutan Kerja Tim

```
Minggu 1  : Tahap 0 (bersama)  → kode SORTIK masuk repo, Core dibuat, interface disepakati
Minggu 1-2: Bebe duluan bikin class User (semua modul butuh ini)
Minggu 2-3: Arthur, Hapidz, Fadhil kerja paralel (pakai stub kalau modul teman belum jadi)
Minggu 4  : Gabung semua, tes, class diagram, latihan demo
```

### Tahap 0: Dikerjakan Bersama (WAJIB sebelum mulai)
1. **Masukkan kode SORTIK asli ke repo ini** sebagai commit pertama (`chore: import original PBL code`). Repo ini masih kosong.
2. **Buat folder Core** (class bersama, tidak dihitung nilai individu):
   - `Database` menggantikan `pdo()`, `db_semua()`, `db_satu()`, `transaksi()`
   - `Request`, `Response` menggantikan `baca_json()`, `kirim_json()`
   - `HttpException` menggantikan `GalatHttp` (properti `public`-nya harus diubah jadi `private` + getter)
   - `Router` dan autoloader
3. **Sepakati interface penghubung antar modul**, supaya bisa saling pakai stub:
   - `User` (abstract): dibuat Bebe, dipakai semua
   - `ProductRepositoryInterface`: dibuat Arthur, dipakai Fadhil
   - `OrderRepositoryInterface` (bagian baca saja): dibuat Fadhil, dipakai Hapidz

> 💡 **Stub** = class pura-pura yang mengimplementasikan interface, isinya data palsu.
> Gunanya: kamu bisa tes modulmu walaupun modul teman belum selesai. Panduan dosen juga bilang nilai individu **tidak dipotong** kalau modulmu jalan dengan stub.

---

## 👤 Bebe: Pengguna & Autentikasi

**Kode lama yang dipindah:**
- `backend/src/auth.php` (login, daftar, keluar, sesi, batas percobaan login)
- `backend/src/password-reset.php` (lupa sandi + kirim email)
- `backend/src/api/kelola.php`, bagian **pengguna** dan **profil (`/saya`)**

**Class yang dibuat:**
- `User` (abstract), turunannya `Pembeli`, `Staff`, `Admin` ⭐ *hierarki*
- `UserRepository`: semua SQL tabel `pengguna`, `sesi`, `login_gagal`
- `AuthService`: login, daftar, batas percobaan
- `PasswordResetService`: lupa sandi
- `MailSender` (interface), implementasinya `ResendMailSender` dan `LogMailSender` ⭐ *interface*
- `AuthController`, `UserController`

**Ide utamanya:**
Sekarang banyak kode berbentuk `if ($u['role'] === 'pembeli')`. Ganti dengan method di class `User`, misalnya:
```php
$user->bolehLihatSemuaPesanan();   // Pembeli: false, Staff/Admin: true
$user->bolehKelolaPengguna();      // hanya Admin: true
```

**Demo OCP:** tambah class `FakeMailSender` baru tanpa mengubah `PasswordResetService`.

**⚠ Hati-hati:**
- Kerjakan **paling awal**, karena semua modul butuh `User` dan pengecekan login.
- Banyak bagian sensitif keamanan (sesi, hash password, `password_version`, batas percobaan). Pindahkan apa adanya, jangan diubah logikanya.

**Tes:** login 3 peran, daftar akun baru, salah password 5x (harus terkunci), lupa sandi, admin edit/hapus pengguna, edit profil.

---

## 👤 Fadhil: Transaksi

**Kode lama yang dipindah:**
- `backend/src/api/pesanan.php` (checkout, bayar, status, batal, bukti transfer)
- `backend/src/api/keranjang.php`
- `backend/cron/batal_kedaluwarsa.php`

**Class yang dibuat:**
- `Order`, `OrderItem`, `CartItem`: entity
- `OrderRepository`, `CartRepository`: semua SQL pesanan & keranjang
- `OrderService`: checkout, bayar, maju status, batal, batal otomatis
- `CartService`
- `PaymentMethod` (interface), implementasinya `TransferPayment` dan `KasirPayment` ⭐ *interface*
- `DeliveryMethod` (abstract), turunannya `AmbilDiToko` dan `AntarKeAlamat` ⭐ *hierarki*
- `OrderController`, `CartController`

**Ide utamanya:**
- Kode `if ($o['bayar'] !== 'Transfer ke admin')` diganti `$payment->butuhBuktiTransfer()`
- Kode `$cara === 'antar' ? ongkir : 0` diganti `$delivery->hitungOngkir($ongkirToko)`
- `OrderService` menerima `PaymentMethod` dan repository lewat **constructor** (ini syarat DIP)

**Demo OCP:** tambah `QrisPayment` tanpa mengubah `OrderService`.
⚠ Kolom database `bayar` hanya menerima 2 nilai, jadi **tanya dosen dulu** apakah boleh menambah migrasi. Kalau tidak boleh, demo cukup lewat stub.

**⚠ Hati-hati (modul paling sulit):**
- **Jangan ubah urutan penguncian data** (`FOR UPDATE`): pengguna → keranjang → produk urut id. Ini yang mencegah stok minus kalau 2 orang checkout bersamaan.
- Satu checkout = satu transaksi DB, walaupun memakai beberapa repository.
- Butuh data produk dari Arthur. Pakai **stub `ProductRepositoryInterface`** dulu.
- Aturan yang harus tetap sama: status hanya maju 1 tahap, harus lunas dulu, maksimal 3 pesanan belum bayar, batal otomatis setelah 2 hari.

**Tes:** tambah keranjang, checkout ambil & antar, unggah bukti, staff konfirmasi bayar, ubah status sampai Selesai, batal oleh pembeli/toko, jalankan `backend/tests/balapan-stok.cjs`.

---

## 👤 Arthur: Data Master (Katalog)

**Kode lama yang dipindah:**
- `backend/src/api/kelola.php`, bagian **produk, kategori, foto, toko, denah rak**
- `backend/src/api/katalog.php` (daftar produk, kategori, rak untuk publik)
- `backend/src/api/berkas.php` (unggah & tampilkan gambar)
- `backend/src/api/toko.php`

**Class yang dibuat:**
- `Product`, `Category`, `Floor`, `Shelf`, `Area`: entity
- `ProductRepository`, `CategoryRepository`, `ShelfRepository`, `StoreRepository`
- `ProductService`, `FileService`
- `StoredFile` (abstract), turunannya `FotoProduk` dan `BuktiTransfer` ⭐ *hierarki*
- `PhotoSource` (interface), implementasinya `UploadedPhoto` dan `ExternalPhoto` ⭐ *interface*
- `ProductController`, `CategoryController`, `ShelfController`, `StoreController`

**Ide utamanya:**
- Kode `if ($jenis === 'bukti')` diganti `$file->bolehDilihat($user)`. Foto: semua boleh. Bukti: hanya pemilik/staff/admin.
- Kode `preg_match('#^https?://#')` diganti `$photo->url()` dan `$photo->bolehDihapus()`.
- Fungsi `harga_jual()` pindah menjadi `$product->hargaJual()`.

**Demo OCP:** tambah jenis sumber foto atau jenis berkas baru tanpa mengubah `FileService`.

**⚠ Hati-hati:**
- **Pekerjaannya paling banyak**, walau tidak serumit transaksi. Mulai dari produk & kategori dulu, rak belakangan.
- `rak_simpan()` (simpan denah) cukup rumit karena mengunci tabel dan menolak hapus rak yang masih berisi barang.
- Logika `stokLama` di edit produk jangan sampai hilang (yang diterapkan hanya selisih stoknya).
- Fadhil butuh `ProductRepositoryInterface` darimu, jadi **buat interface-nya duluan**.

**Tes:** tambah/edit/hapus produk dengan foto, tambah/hapus kategori, edit denah rak, pindah rak produk, pengaturan toko (logo, QRIS, rekening).

---

## 👤 Hapidz: Laporan & Keuangan

**Kode lama yang dipindah:**
- `backend/src/api/keuangan.php` (CRUD pengeluaran)
- **Perhitungan dari `public/assets/js/toko/keuangan.js` pindah ke PHP**: pendapatan, piutang, laba, grafik 6 bulan, ekspor CSV

**Class yang dibuat:**
- `Expense`: entity pengeluaran
- `FinanceReport`: hasil ringkasan (pendapatan, piutang, pengeluaran, laba)
- `ExpenseRepository`, `FinanceRepository` (SQL baca pesanan lunas/belum lunas)
- `FinanceReportService`: tempat hitung-hitungannya
- `ReportExporter` (interface), implementasinya `JsonReportExporter` dan `CsvReportExporter` ⭐ *interface*
- `TabularExporter` (abstract), turunannya `CsvReportExporter` dan `TsvReportExporter` ⭐ *hierarki*
- `ReportController`, `ExpenseController`

**Ide utamanya:**
- Endpoint baru `GET /api/laporan/keuangan?format=json` atau `?format=csv`.
- Format dipilih dari daftar exporter, **tanpa `switch ($format)`**.
- `keuangan.js` diubah sedikit supaya mengambil angka dari server, bukan menghitung sendiri. PDF tetap dibuat di browser.

**Demo OCP:** tambah `TsvReportExporter` (atau format lain) tanpa mengubah `ReportController`.

**⚠ Hati-hati:**
- Kode PHP-nya sedikit, jadi **harus memindahkan hitungan dari JS** supaya syarat 3 class, hierarki, dan interface terpenuhi.
- Angka hasil server harus **sama persis** dengan tampilan lama. Cocokkan sebelum dan sesudah.
- Butuh data pesanan dari Fadhil. Pakai **stub** dulu.
- Modul paling ringan, jadi kalau sudah selesai **bantu membuat Core dan class diagram kelompok**.

**Tes:** tambah/hapus pengeluaran, angka di kartu ringkasan sama dengan sebelum refactor, grafik 6 bulan, unduh CSV & PDF.

---

## ✅ Checklist Pribadi (semua orang)

- [ ] Minimal 3 class konkret di modulku
- [ ] Tidak ada properti `public`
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
