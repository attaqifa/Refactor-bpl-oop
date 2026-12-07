# Arahan Refactor SORTIK ke Java OOP (Proyek Akhir PBO)

**Hasil akhirnya 100% Java.** Backend SORTIK ditulis ulang dari nol dalam Java berbasis class, di folder `backend-java/`.

- **Tetap**: tampilan (`public/`, HTML + JS) dan database PostgreSQL (tabel dan data sama).
- **Baru**: semua kode server ditulis dalam Java.
- **Dihapus di akhir**: folder `backend/` yang lama. Selama mengerjakan, folder itu **hanya dibaca** sebagai contekan fitur
  ("fitur ini dulu kerjanya bagaimana"), tidak dijalankan bersama Java dan tidak dicampur.

Alamat API (`/api/...`) dan isi JSON-nya harus sama dengan yang sekarang, supaya tampilan tetap jalan tanpa diubah.

---

## 1. Konsepnya dulu (bahasa sederhana)

Bayangkan restoran. Pembeli (browser) memesan, pesanan diteruskan ke dalam, lalu makanan diantar kembali.

```
Browser → Router → Controller → Service → Repository → Database
```

| Nama | Artinya | Di restoran | Contoh di SORTIK |
|---|---|---|---|
| **Router** | Pengarah: alamat ini diurus siapa | Resepsionis | `/api/pesanan` → `OrderController` |
| **Controller** | Menerima permintaan, membalas JSON | Pelayan | `OrderController` |
| **Service** | Memikirkan aturan bisnis | Koki | `OrderService`: stok cukup? total berapa? |
| **Repository** | Satu-satunya yang menulis SQL | Penjaga gudang | `JdbcOrderRepository` |
| **Entity** | Wadah data | Bahan makanan | `Order`, `Product`, `User` |
| **Interface** | Daftar janji: *apa* yang bisa dilakukan, tanpa *caranya* | Menu | `ProductRepository`: `findById()`, `save()` |

Kenapa pakai interface? Service hanya kenal janjinya (`ProductRepository`), bukan caranya (`JdbcProductRepository`).
Jadi isinya bisa diganti, misalnya dengan data palsu (**stub**) saat modul teman belum jadi, tanpa mengubah Service.
Ini sama persis dengan `Bank` yang hanya kenal `AccountRepository` di praktikum Pertemuan 11.

---

## 2. Teknologi (mengikuti praktikum)

Acuan: **Pertemuan 11** (SOLID, Bank Mini) untuk gaya class/interface, dan **Pertemuan 13** (JDBC, `DBHelper`) untuk database.
Tanpa Maven, tanpa framework.

| Kebutuhan | Pilihan | Sudah diajarkan? |
|---|---|---|
| Bahasa & editor | **JDK 17**, NetBeans atau VS Code + Extension Pack for Java | ✅ |
| Database | **JDBC** (`DriverManager`, `PreparedStatement`, `ResultSet`) | ✅ Pertemuan 13 (di kelas MySQL, di sini PostgreSQL) |
| Driver DB | `postgresql-42.x.jar`, ditambahkan manual (NetBeans: *Libraries → Add JAR/Folder*) | ✅ caranya sama dengan Connector/J |
| Web server | `com.sun.net.httpserver.HttpServer` (bawaan JDK) | ❌ baru |
| JSON | `gson-2.x.jar` | ❌ baru, cukup `toJson()` / `fromJson()` |
| Hash sandi | `bcprov-jdk18on.jar` (Bouncy Castle), untuk Argon2id | ❌ baru, hanya Bebe |
| Email | `java.net.http.HttpClient` (bawaan JDK) | ❌ baru, hanya Bebe |

Semua JAR disimpan di `backend-java/lib/` dan ikut di-commit, supaya versi semua anggota sama.

### Tiga hal baru yang perlu dipelajari

- **`HttpServer`**: `server.createContext("/api", handler)` lalu `server.start()`. Setiap request masuk ke
  `handle(HttpExchange ex)`; dari situ kita baca alamat, header, dan isi, lalu menulis balasan.
  Bagian ini ditulis **sekali** di `core/`, jadi anggota lain cukup menulis Controller.
- **Upload gambar**: `HttpServer` tidak bisa membaca kiriman berkas dari form. Pembacanya ditulis sekali di
  `core/MultipartParser`, dipakai untuk foto produk, avatar, logo/QRIS toko, dan bukti transfer.
- **Transaksi database**: beberapa query yang harus berhasil semua atau gagal semua (contoh: checkout).
  ```java
  try (Connection conn = Database.getConnection()) {
      conn.setAutoCommit(false);   // mulai transaksi
      try {
          // semua query memakai conn yang SAMA
          conn.commit();           // semua berhasil → simpan
      } catch (SQLException e) {
          conn.rollback();         // ada yang gagal → batalkan semua
          throw e;
      }
  }
  ```

---

## 3. Pembagian modul (4 orang)

| # | Modul | Isi fitur | Yang dibedakan lewat class turunan |
|---|---|---|---|
| 1 | **Pengguna & Autentikasi** (Bebe) | Login, daftar, keluar, sesi, lupa sandi, batas salah login, kelola pengguna, profil | Hak akses pembeli / staff / admin |
| 2 | **Data Master / Katalog** (Arthur) | Produk, kategori, foto, denah rak, pengaturan toko | Jenis berkas (foto vs bukti), sumber foto (unggahan vs tautan) |
| 3 | **Transaksi** (Fadhil) *(wajib ada)* | Keranjang, checkout, bayar, status, batal, bukti transfer, batal otomatis | Cara bayar, cara ambil barang |
| 4 | **Laporan & Keuangan** (Hapidz) | Pengeluaran, ringkasan keuangan, ekspor laporan | Format laporan (JSON, CSV, …) |

**Core (bersama, tidak dihitung nilai individu):**
`Main`, `Database`, `Env`, `HttpException`, `Router`, `Request`, `Response`, `MultipartParser`, `StaticFileHandler`, `Validator`.

---

## 4. Struktur proyek

```
backend-java/
  lib/            postgresql-42.x.jar, gson-2.x.jar, bcprov-jdk18on.jar
  src/id/ac/polinema/sortik/
    Main.java     ← seperti Main di Bank Mini: membuat semua objek (new) dan menyambungkannya
    core/         Database, Env, HttpException, Router, Request, Response, MultipartParser, ...
    auth/         (Bebe)   + mail/
    catalog/      (Arthur) + file/, photo/
    order/        (Fadhil) + payment/, delivery/
    report/       (Hapidz) + export/
```

Setiap modul berisi folder yang sama: `entity/`, `repository/`, `service/`, `controller/`, `stub/`.
Folder tambahan (`mail/`, `payment/`, dst.) tempat hierarki dan interface. Detailnya ada di [backend-java/README.md](../backend-java/README.md).

Menjalankan tanpa IDE (dari folder `backend-java/`, PowerShell):

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" id.ac.polinema.sortik.Main
```

Aturan menulis kode:
- **Nama interface bersih, nama implementasi menyebut caranya.** `ProductRepository` → `JdbcProductRepository`, stub-nya `StubProductRepository` (isi `ArrayList`/`LinkedHashMap`, seperti `InMemoryAccountRepository`).
- Repository **tidak** dibuat generik (`Repository<T>`), sesuai saran jobsheet.
- Semua field `private`, diisi lewat constructor, dibaca lewat getter. Entity punya `static fromRow(ResultSet rs)` seperti Pertemuan 13.
- Galat memakai exception sendiri (seperti `InsufficientBalanceException`), contoh `new HttpException(404, "Pesanan tidak ditemukan.")`.
- Entity tanpa SQL. SQL hanya di Repository. Controller tidak menulis SQL dan tidak menghitung aturan.

---

## 5. Rancangan class per modul

### 5.1 Pengguna & Autentikasi (Bebe)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Pembeli`, `Staff`, `Admin`, `JdbcUserRepository`, `AuthService`, `PasswordResetService`, `AuthController`, `UserController` |
| Hierarki | `abstract class User` dengan `bolehLihatSemuaPesanan()`, `bolehKelolaToko()`, `bolehKelolaPengguna()`, `label()`. Turunan: `Pembeli`, `Staff`, `Admin`. Pemanggil cukup `user.bolehKelolaToko()`, tanpa `if (role.equals(...))`. |
| Interface | `MailSender`: `ResendMailSender` (kirim email sungguhan) dan `LogMailSender` (cetak ke konsol, untuk demo) |
| DIP | `PasswordResetService(UserRepository repo, MailSender mailer)` |
| OCP (demo) | Tambah `FakeMailSender` tanpa mengubah `PasswordResetService` |
| Catatan | `UserFactory.fromRow(rs)` satu-satunya tempat `switch (role)`, karena tugasnya memang memilih objek yang dibuat |

### 5.2 Data Master / Katalog (Arthur)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Product`, `Category`, `Floor`/`Shelf`/`Area`, `JdbcProductRepository`, `JdbcCategoryRepository`, `JdbcShelfRepository`, `JdbcStoreRepository`, `ProductService`, `FileService` |
| Hierarki | `abstract class StoredFile` dengan `cacheControl()` dan `bolehDilihat(User u)`. Turunan: `FotoProduk` (semua boleh lihat) dan `BuktiTransfer` (hanya pemilik/staff/admin). |
| Interface | `PhotoSource` dengan `url()` dan `bolehDihapus()`: `UploadedPhoto` (berkas unggahan) dan `ExternalPhoto` (tautan `https://`) |
| DIP | `ProductService(ProductRepository repo, FileStorage storage)` |
| Catatan | Harga jual dihitung di `product.hargaJual()`. Berkas disimpan di kolom BYTEA lewat `setBytes()` / `getBytes()`. |
| OCP (demo) | Tambah sumber foto atau jenis berkas baru tanpa mengubah `FileService` |

### 5.3 Transaksi (Fadhil, wajib)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Order`, `OrderItem`, `CartItem`, `JdbcOrderRepository`, `JdbcCartRepository`, `OrderService`, `CartService`, `OrderController`, `CartController` |
| Interface | `PaymentMethod` dengan `nama()`, `butuhBuktiTransfer()`, `label()`: `TransferPayment` dan `KasirPayment` |
| Hierarki | `abstract class DeliveryMethod` dengan `hitungOngkir(int ongkirToko)` dan `validasiAlamat(String alamat)`: `AmbilDiToko` (ongkir 0) dan `AntarKeAlamat` (pakai ongkir toko, alamat wajib) |
| DIP | `OrderService(OrderRepository, CartRepository, ProductRepository, PaymentMethodRegistry)` |
| Transaksi | Satu checkout = satu transaksi. Semua repository memakai **`Connection` yang sama** (lihat bagian 2). |
| Batal otomatis | `ScheduledExecutorService` (bawaan JDK) di `Main.java` memanggil `orderService.batalKedaluwarsa()` tiap beberapa menit |
| OCP (demo) | Tambah `QrisPayment implements PaymentMethod` dan daftarkan di `Main.java`, tanpa mengubah `OrderService`. ⚠ Kolom `pesanan.bayar` hanya menerima 2 nilai, jadi menyimpan nilai baru butuh perubahan tabel. **Tanya dosen dulu**; kalau tidak boleh, demo cukup lewat stub. |
| Wajib dijaga | Urutan kunci data (`SELECT ... FOR UPDATE`): pengguna → keranjang → produk urut id. Ini yang mencegah stok minus saat 2 orang checkout bersamaan. |

### 5.4 Laporan & Keuangan (Hapidz)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Expense`, `FinanceReport`, `JdbcExpenseRepository`, `FinanceReportService`, `ReportController`, `ExpenseController` |
| Interface | `ReportExporter` dengan `contentType()`, `fileName()`, `render(FinanceReport r)`: `JsonReportExporter` dan `CsvReportExporter` |
| Hierarki | `abstract class TabularExporter`: `CsvReportExporter` dan `TsvReportExporter` |
| DIP | `ReportController(FinanceReportService svc, ExporterRegistry exporters)`, format dipilih lewat `?format=csv` tanpa `switch` |
| Catatan | Hitungan pendapatan, piutang, laba, dan grafik 6 bulan yang sekarang ada di JS tampilan dipindah ke `FinanceReportService`. Endpoint baru: `GET /api/laporan/keuangan?format=json` / `csv`. |
| OCP (demo) | Tambah `HtmlPrintExporter` tanpa mengubah `ReportController` |

---

## 6. Perilaku yang harus tetap sama

Tampilan sudah bergantung pada hal-hal ini, jadi server Java wajib meniru:

| Perilaku | Dibuat di |
|---|---|
| Galat dikirim sebagai `{"error": "pesan"}` + kode status; galat tak terduga → 500 `"Terjadi kesalahan di server."` | `core.Router` |
| Header `Cache-Control: no-store`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: same-origin` di semua `/api/*` | `core.Router` |
| Tolak request dari website lain (cek origin) | `core.Router` |
| Body bukan JSON → 415, JSON rusak → 400 | `core.Request.readJson()` |
| Cookie login bernama `sortik`, datanya di tabel `sesi` | Modul Pengguna (semua orang login ulang sekali, wajar) |
| Sandi tersimpan sebagai hash Argon2id | Modul Pengguna, verifikasi pakai Bouncy Castle |
| Pengaturan DB dari file `.env` | `core.Env` (jangan tulis password di kode) |

---

## 7. Contekan: fitur lama ada di file mana

Hanya untuk **dibaca**, supaya tahu fitur yang harus dibuat ulang di Java.

| File lama | Isinya | Dipindah ke |
|---|---|---|
| `backend/src/db.php`, `backend/src/http.php`, `backend/public/index.php` | Koneksi DB, format galat, daftar alamat API | Core |
| `backend/src/auth.php`, `backend/src/password-reset.php` | Login, sesi, lupa sandi | Pengguna |
| `backend/src/api/kelola.php` | Produk, kategori, pengguna, profil, toko, rak | Dibagi ke Pengguna & Katalog |
| `backend/src/api/katalog.php`, `berkas.php`, `toko.php` | Katalog publik, berkas, toko | Katalog |
| `backend/src/api/keranjang.php`, `pesanan.php`, `backend/cron/batal_kedaluwarsa.php` | Keranjang, pesanan, batal otomatis | Transaksi |
| `backend/src/api/keuangan.php`, `public/assets/js/toko/keuangan.js` | Pengeluaran, hitungan laporan | Laporan |

---

## 8. Checklist syarat per mahasiswa

- [ ] Minimal **3 class konkret** di modul sendiri (Core tidak dihitung)
- [ ] **Tidak ada field `public`**
- [ ] **1 hierarki**: 1 induk + 2 turunan dengan `@Override`, dipanggil lewat tipe induk **tanpa `if`/`switch` jenis**
- [ ] **1 interface** dengan 2 implementasi
- [ ] **SRP**: entity / repository / service / controller terpisah; SQL hanya di repository
- [ ] **DIP**: minimal 1 dependensi masuk lewat constructor bertipe interface/abstract
- [ ] **OCP**: siap demo menambah 1 jenis baru tanpa mengubah class pemakai
- [ ] Class **benar-benar dipakai** aplikasi yang berjalan
- [ ] **Dokumen individu** (maks. 2 halaman): class diagram modul + alasan desain
- [ ] **Paham kode sendiri**: tanya jawab 15 poin, bisa diminta mengubah kode langsung

---

## 9. Langkah kerja

1. **Setup proyek (bersama).** Buat `backend-java/` berisi `lib/` (3 JAR) dan `Main.java` yang bisa menjawab
   `GET /api/kesehatan`, menampilkan halaman dari `public/`, dan terhubung ke database lewat `.env`.
2. **Sepakati interface antar modul (bersama).** `User` (abstract), `ProductRepository`, `OrderRepository` (bagian baca), `PaymentMethod`.
   Setelah itu tiap orang bisa kerja bersamaan memakai stub.
3. **Lengkapi Core.** Database, Env, HttpException, Router (galat, header, cek origin), Request/Response, MultipartParser, Validator.
4. **Kerjakan modul per fitur.** Buat satu fitur, tes lewat halaman web atau Postman, commit, lanjut fitur berikutnya.
5. **Gabung.** Semua modul masuk `main`, aplikasi jalan penuh dengan server Java. Hapus folder `backend/` lama (masih tersimpan di riwayat Git).
6. **Uji ulang semua fitur**: login 3 peran, CRUD produk, checkout + bayar + status + batal, unggah bukti, laporan.
   Jalankan juga tes rebutan stok: `node backend/tests/balapan-stok.cjs http://127.0.0.1:7070` (pindahkan skrip ini ke `tests/` sebelum `backend/` dihapus).
7. **Dokumentasi**: class diagram kelompok dan dokumen individu.
8. **Latihan demo OCP**: siapkan class baru (`QrisPayment`, `TsvReportExporter`, `FakeMailSender`) untuk ditambahkan saat demo.

---

## 10. Aturan Git (nilai kerja tim 10 poin)

- Tiap orang kerja di branch sendiri: `refactor/auth`, `refactor/catalog`, `refactor/order`, `refactor/report`, dan `refactor/core` untuk Core.
- Masuk `main` hanya lewat **pull request**, direview minimal 1 teman.
- Commit kecil dan sering, format Conventional Commits (`refactor(order): add OrderRepository`).
- Commit atas nama pemilik modul, karena kontribusi dicek dari riwayat Git.
- Jangan commit `out/`, `build/`, `dist/`, `nbproject/private/`, `.vscode/`, `.idea/`, `.env`. Folder `lib/` **ikut** di-commit.

## 11. Pembobotan nilai

- **Kelompok (40)**: class diagram 10, aplikasi berjalan 15, commit/PR merata 10, demo 5.
- **Individu (60)**: pewarisan & polimorfisme 10, interface 10, enkapsulasi 5, SRP+DIP 10, OCP 5, dokumentasi 5, tanya jawab 15.
- Design pattern tambahan (Factory, Registry) **tidak menambah nilai**, tapi boleh dipakai.
