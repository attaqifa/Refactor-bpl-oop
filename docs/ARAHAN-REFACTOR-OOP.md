# Arahan Refactor SORTIK ke OOP (Proyek Akhir PBO)

Dokumen ini memetakan panduan *Proyek Akhir PBO: Refactoring Proyek PBL ke OOP* ke kode SORTIK.
Isinya: kondisi kode sekarang, pembagian 4 modul, rancangan class per modul, dan langkah kerja.

> Prinsip utama: **fitur dan database tidak berubah**. Yang diubah hanya struktur kode backend PHP.
> Kontrak API JSON (`/api/...`) dijaga sama persis, jadi frontend (HTML + JS) praktis tidak perlu disentuh.

---

## 1. Kondisi kode sekarang

| Bagian | Isi | Catatan untuk refactor |
|---|---|---|
| `backend/public/index.php` | Router: tabel `[metode, regex, nama_fungsi]` | Diganti router yang memanggil method controller |
| `backend/src/db.php` | `pdo()`, `db_semua()`, `db_satu()`, `transaksi()` | Jadi class bersama `Database` |
| `backend/src/http.php` | `GalatHttp`, `kirim_json()`, `baca_json()` | Jadi `Request`/`Response`; `GalatHttp` punya properti **public** (`public readonly int $status`) sehingga melanggar syarat enkapsulasi dan harus diubah |
| `backend/src/auth.php` | Sesi (`PenyimpanSesiDb`), login, daftar, rate limit, `wajib_peran()` | Modul Pengguna |
| `backend/src/password-reset.php` | Lupa sandi + kirim email via Resend (cURL) | Modul Pengguna |
| `backend/src/api/kelola.php` | Validasi, foto, produk, kategori, pengguna, profil, toko, denah rak | Campuran, perlu dipecah ke beberapa modul |
| `backend/src/api/katalog.php` | Daftar kategori, produk, denah rak (publik) | Modul Data Master |
| `backend/src/api/berkas.php` | Unggah & sajikan berkas (BYTEA di PostgreSQL) | Modul Data Master |
| `backend/src/api/keranjang.php` | Keranjang + `harga_jual()` | Modul Transaksi |
| `backend/src/api/pesanan.php` | Checkout, bayar, status, batal, bukti, kedaluwarsa | Modul Transaksi |
| `backend/src/api/keuangan.php` | CRUD pengeluaran | Modul Laporan |
| `backend/cron/batal_kedaluwarsa.php` | Cron pembatalan otomatis | Ikut memakai `OrderService` |
| `public/**` | HTML + JS vanilla, memanggil API | Tampilan. Sudah **tanpa SQL**, jadi syarat SRP untuk file tampilan sudah terpenuhi |

Gaya kode sekarang **prosedural**: setiap endpoint adalah fungsi yang memvalidasi input, menjalankan SQL,
dan mengirim JSON sekaligus. Akibatnya SRP, DIP, dan polimorfisme belum ada sama sekali.
Yang sudah berupa class baru `GalatHttp` dan `PenyimpanSesiDb` (yang mengimplementasikan `SessionHandlerInterface`).

### Titik `if`/`switch` per jenis yang menjadi bahan hierarki class

| Lokasi | Percabangan | Kandidat hierarki |
|---|---|---|
| `pesanan.php` `pesanan_milik`, `pesanan_daftar`, `pesanan_batal`; `berkas.php` `berkas_sajikan` | `if ($u['role'] === 'pembeli')`, dan alasan batal dibedakan per peran | `User` → `Pembeli`, `Staff`, `Admin` |
| `auth.php` `wajib_peran(...)`, `masuk()` | Daftar peran yang boleh, label nama peran | Method `User::bolehKelola…()`, `User::label()` |
| `pesanan.php` `pesanan_buat` | `$cara === 'antar'` menentukan ongkir dan wajib/tidaknya alamat | `DeliveryMethod` → `AmbilDiToko`, `AntarKeAlamat` |
| `pesanan.php` `pesanan_bukti` | `$o['bayar'] !== 'Transfer ke admin'` menentukan boleh/tidaknya unggah bukti | `PaymentMethod` → `TransferPayment`, `KasirPayment` |
| `berkas.php` `berkas_sajikan` | `$jenis === 'bukti'` (cek pemilik) vs `'foto'` (publik, cache 1 hari) | `StoredFile` → `FotoProduk`, `BuktiTransfer` |
| `katalog.php` `foto_url`, `kelola.php` `bersihkan_foto` | `preg_match('#^https?://#')`: tautan luar vs berkas unggahan | `PhotoSource` → `ExternalPhoto`, `UploadedPhoto` |
| `public/assets/js/toko/keuangan.js` | Ekspor CSV dan PDF ditulis terpisah di browser | `ReportExporter` → `JsonExporter`, `CsvExporter`, … |

---

## 2. Pembagian modul (4 orang)

| # | Modul | Cakupan fitur | Perilaku berbeda per jenis |
|---|---|---|---|
| 1 | **Pengguna & Autentikasi** | Login, daftar, keluar, sesi, lupa/atur sandi, rate limit, kelola pengguna (admin), profil `/saya` | Hak akses per peran (pembeli/staff/admin) |
| 2 | **Data Master (Katalog)** | Produk, kategori, foto/berkas, denah rak (lantai, rak, area), pengaturan toko & rekening | Jenis berkas (foto vs bukti) dan sumber foto (unggahan vs tautan) |
| 3 | **Transaksi** *(wajib ada)* | Keranjang, checkout, konfirmasi bayar, status, batal, bukti transfer, batal kedaluwarsa (cron) | Metode pembayaran dan cara pengambilan |
| 4 | **Laporan & Keuangan** | Pengeluaran, ringkasan keuangan (pendapatan, piutang, laba, 6 bulan), ekspor laporan | Format keluaran laporan |

**Infrastruktur bersama** (dikerjakan bersama di awal, tidak dihitung ke syarat 3 class konkret):
`Database`, `Request`, `Response`, `Router`, `HttpException`, `Validator`, autoloader.

---

## 3. Rancangan class per modul

Konvensi folder yang disarankan (tanpa Composer, cukup `spl_autoload_register`):

```
backend/src/
  Core/        Database, Router, Request, Response, HttpException, Validator
  Auth/        Entity/ Repository/ Service/ Controller/ ...
  Catalog/     Entity/ Repository/ Service/ Controller/ ...
  Order/       Entity/ Repository/ Service/ Controller/ Payment/ Delivery/
  Report/      Entity/ Repository/ Service/ Controller/ Export/
backend/public/index.php   ← composition root: membuat objek dan menyuntikkan dependensi
```

Aturan SRP yang berlaku di semua modul:
- **Entity**: hanya data dan aturan bisnis kecil. Tanpa SQL, tanpa `$_GET`/`$_POST`, tanpa `echo`.
- **Repository**: satu-satunya tempat SQL.
- **Service**: logika dan transaksi, memanggil repository lewat interface.
- **Controller**: membaca request, memanggil service, lalu mengirim response JSON.

### 3.1 Modul Pengguna & Autentikasi

| Komponen | Rancangan |
|---|---|
| Class konkret | `Pembeli`, `Staff`, `Admin`, `UserRepository`, `AuthService`, `AuthController`, `UserController` |
| Pewarisan & polimorfisme | `abstract class User` dengan method `bolehLihatSemuaPesanan(): bool`, `bolehKelolaToko(): bool`, `bolehKelolaPengguna(): bool`, `alasanBatalDefault(): string`, `label(): string`. Subclass: `Pembeli`, `Staff`, `Admin`. Pemanggil cukup `$user->bolehKelolaToko()`, tanpa `if ($role === ...)`. |
| Interface | `MailSender` dengan implementasi `ResendMailSender` (cURL ke Resend) dan `LogMailSender` (menulis ke `error_log`, untuk dev/demo). Alternatif: `PasswordHasher` (`Argon2Hasher`, …). |
| SRP | `UserRepository` memuat semua SQL `pengguna`, `login_gagal`, `sesi`. `AuthService` berisi login, daftar, reset, dan rate limit. |
| DIP | `PasswordResetService(UserRepository $repo, MailSender $mailer)` |
| OCP (demo) | Tambah `SmtpMailSender`/`FakeMailSender` tanpa mengubah `PasswordResetService`, **atau** tambah peran baru (mis. `Kasir extends User`) tanpa mengubah service yang memakai `User`. Catatan: peran baru butuh perubahan CHECK di DB, jadi demo lewat `MailSender` lebih aman. |
| Factory | `UserFactory::fromRow(array $row): User`. Ini satu-satunya tempat `match ($row['role'])`, yang wajar sebagai pembuat objek. |

### 3.2 Modul Data Master (Katalog)

| Komponen | Rancangan |
|---|---|
| Class konkret | `Product`, `Category`, `Floor`/`Shelf`/`Area`, `ProductRepository`, `CategoryRepository`, `ShelfRepository`, `StoreRepository`, `ProductService`, `FileService` |
| Pewarisan & polimorfisme | `abstract class StoredFile` dengan `jenis(): string`, `cacheControl(): string`, `bolehDilihat(?User $u, FileRepository $r): bool`. Subclass: `FotoProduk` (publik, cache 1 hari) dan `BuktiTransfer` (hanya pemilik/staff/admin). Ini menggantikan `if ($jenis === 'bukti')` di `berkas_sajikan`. |
| Interface | `PhotoSource` dengan `url(): string` dan `bolehDihapus(): bool`. Implementasi: `UploadedPhoto` (`/api/berkas/foto/...`, boleh dihapus) dan `ExternalPhoto` (tautan `https://` dari seed, tidak dihapus). Ini menggantikan `preg_match('#^https?://#')` di `foto_url` dan `bersihkan_foto`. |
| SRP | Semua SQL produk/kategori/rak/toko/berkas pindah ke repository. `Product::hargaJual()` menggantikan `harga_jual()`. |
| DIP | `ProductService(ProductRepository $repo, FileStorage $storage)`, dengan `FileStorage` sebagai interface (`DatabaseFileStorage` menyimpan ke tabel `berkas`). |
| OCP (demo) | Tambah `ImportedPhoto`/sumber foto baru, atau subclass `StoredFile` baru, tanpa mengubah `FileService`. |

### 3.3 Modul Transaksi (wajib)

| Komponen | Rancangan |
|---|---|
| Class konkret | `Order`, `OrderItem`, `CartItem`, `OrderRepository`, `CartRepository`, `OrderService`, `CartService`, `OrderController` |
| Interface | `PaymentMethod` dengan `nama(): string` (nilai DB: `'Transfer ke admin'` / `'Bayar di kasir'`), `butuhBuktiTransfer(): bool`, `label(): string`. Implementasi: `TransferPayment`, `KasirPayment`. Ini menggantikan `if ($o['bayar'] !== 'Transfer ke admin')` di `pesanan_bukti`. |
| Pewarisan & polimorfisme | `abstract class DeliveryMethod` dengan `kode(): string` (`'ambil'`/`'antar'`), `hitungOngkir(int $ongkirToko): int`, `validasiAlamat(string $alamat): void`. Subclass: `AmbilDiToko` (ongkir 0, alamat diabaikan) dan `AntarKeAlamat` (ongkir dari toko, alamat wajib). Ini menggantikan `$cara === 'antar' ? ... : 0`. |
| SRP | `OrderRepository` memuat SQL `pesanan`, `pesanan_item`, dan kunci baris (`FOR UPDATE`). `OrderService` berisi checkout, bayar, maju status, batal, dan batal kedaluwarsa. `Order` menghitung `subtotal()`, `total()`, `kode()`. |
| DIP | `OrderService(OrderRepository, CartRepository, ProductRepository, PaymentMethodRegistry)`. Repository modul lain diterima lewat **interface**, sehingga bisa diuji dengan stub kalau modul teman belum jadi. |
| OCP (demo) | Tambah `QrisPayment implements PaymentMethod` lalu daftarkan di `PaymentMethodRegistry` (di `index.php`), tanpa mengubah `OrderService`. ⚠ Kolom `pesanan.bayar` punya CHECK `('Transfer ke admin','Bayar di kasir')`, jadi menyimpan nilai baru butuh migrasi kecil. Konfirmasi dulu ke dosen apakah itu boleh. Kalau tidak boleh, demo OCP cukup lewat unit test atau stub tanpa menyimpan ke DB. |
| Yang harus dijaga | Seluruh logika anti-balapan stok: urutan penguncian (pengguna → keranjang → produk `ORDER BY id`), batas `MAKS_PESANAN_TERBUKA`, `HARI_TAHAN`, harga dikunci di `pesanan_item`. Uji ulang dengan `backend/tests/balapan-stok.cjs`. |

### 3.4 Modul Laporan & Keuangan

| Komponen | Rancangan |
|---|---|
| Class konkret | `Expense`, `ExpenseRepository`, `FinanceReport` (ringkasan), `FinanceReportService`, `ReportController` |
| Pewarisan/interface | `interface ReportExporter` dengan `contentType(): string`, `fileName(): string`, `render(FinanceReport $r): string`. Implementasi: `JsonReportExporter` dan `CsvReportExporter`. Bisa juga dibuat `abstract class TabularExporter` sebagai induk CSV/TSV supaya memenuhi syarat pewarisan (1 induk, 2 subclass). |
| SRP | Perhitungan pendapatan (pesanan lunas), piutang (belum lunas, tidak batal), pengeluaran, laba, dan 6 bulan **dipindah dari `keuangan.js` ke `FinanceReportService`**. SQL ada di repository. |
| DIP | `ReportController(FinanceReportService $svc, ExporterRegistry $exporters)`, dengan exporter dipilih lewat `?format=csv`. Tidak ada `switch ($format)`. |
| OCP (demo) | Tambah `TsvReportExporter` atau `HtmlPrintExporter` tanpa mengubah `ReportController`/`FinanceReportService`. |
| Catatan | Modul ini menambah endpoint baru (mis. `GET /api/laporan/keuangan?format=json|csv`) dan sedikit mengubah `keuangan.js` agar memakai hasil server. Tampilan dan fiturnya tetap sama. PDF boleh tetap dibuat jsPDF di browser dari data JSON. |

---

## 4. Checklist syarat per mahasiswa

Setiap pemegang modul memastikan modulnya sendiri memenuhi:

- [ ] Minimal **3 class konkret** di luar class bersama (`Database` dkk.)
- [ ] **Tidak ada properti `public`**; semua atribut `private`/`protected`, diakses lewat constructor/method
- [ ] **1 hierarki**: 1 induk (abstract boleh) dan 2 subclass, method di-override, dipanggil lewat tipe induk **tanpa `if`/`switch` jenis**
- [ ] **1 interface** dengan 2 implementasi
- [ ] **SRP**: entity / repository / service terpisah; tidak ada SQL di entity maupun file tampilan
- [ ] **DIP**: minimal 1 dependensi masuk lewat constructor bertipe interface/abstract
- [ ] **OCP**: siap demo menambah 1 jenis baru tanpa mengubah class pemakai
- [ ] Class **benar-benar dipanggil** dari aplikasi yang berjalan, bukan class yatim
- [ ] **Dokumen individu** (maks. 2 halaman): class diagram modul + alasan desain (1–2 kalimat per pilihan: kenapa interface vs abstract class, kenapa class dibagi begitu)
- [ ] Paham kodenya sendiri karena **tanya jawab 15 poin** dan bisa diminta mengubah kode langsung

---

## 5. Langkah kerja yang disarankan

1. **Sepakati kontrak dulu (hari 1, bersama).** Tulis interface lintas modul, misalnya
   `UserRepositoryInterface`, `ProductRepositoryInterface`, `PaymentMethod`, dan class `User` abstrak.
   Dengan begitu tiap modul bisa diuji memakai **stub**, dan nilai individu aman walaupun modul teman terlambat.
2. **Infrastruktur bersama.** Buat `Core/` (Database, Router, Request, Response, HttpException, Validator,
   autoloader). Ubah `index.php` menjadi composition root. Ganti `GalatHttp` agar tidak memakai properti public.
3. **Migrasi bertahap per endpoint.** Router baru bisa memanggil controller **atau** fungsi lama, jadi
   aplikasi tetap jalan selama refactor. Pindahkan satu endpoint, tes, commit, lalu lanjut ke endpoint berikutnya.
4. **Hapus kode prosedural lama** setelah semua endpoint modul pindah, termasuk `cron/batal_kedaluwarsa.php` yang dialihkan ke `OrderService`.
5. **Uji regresi** tiap modul: login per peran, CRUD produk, checkout + bayar + status + batal, unggah bukti, laporan.
   Jalankan juga `backend/tests/balapan-stok.cjs`.
6. **Dokumentasi**: class diagram kelompok (PNG/PDF) dan dokumen individu per modul.
7. **Latihan demo OCP**: siapkan class jenis baru (mis. `QrisPayment`, `TsvReportExporter`, `LogMailSender`)
   yang ditambahkan langsung saat demo.

## 6. Aturan Git (dinilai: kerja tim 10 poin)

- Satu repository kelompok. Setiap orang bekerja di branch modulnya sendiri, misalnya `refactor/auth`, `refactor/catalog`,
  `refactor/order`, `refactor/report`, dan `refactor/core` untuk infrastruktur.
- Masuk ke `main` hanya lewat **pull request**, direview minimal oleh 1 anggota lain.
- Commit kecil dan sering, memakai Conventional Commits (`refactor(order): extract OrderRepository`).
- Commit dan PR harus atas nama pemegang modul, karena kontribusi dicek dari riwayat Git.

## 7. Pembobotan nilai (ringkas)

- **Kelompok (40)**: class diagram 10, aplikasi terintegrasi & berjalan 15, commit/PR merata 10, demo 5.
- **Individu (60)**: pewarisan & polimorfisme 10, interface 10, enkapsulasi 5, SRP+DIP 10, OCP 5, dokumentasi 5, tanya jawab 15.
- Design pattern di luar yang diminta (Factory, Registry, dll.) **tidak menambah nilai**, tapi boleh dipakai selama tidak mengganggu syarat di atas.
