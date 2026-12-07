# Arahan Refactor SORTIK ke Java OOP (Proyek Akhir PBO)

**Hasil akhirnya 100% Java, berupa program terminal (menu teks).** SORTIK ditulis ulang dalam Java berbasis class, di folder `backend-java/`.

- **Tetap**: database PostgreSQL (tabel dan data sama) dan semua fitur toko.
- **Baru**: seluruh kode ditulis dalam Java. Tampilannya menu di terminal, bukan halaman web.
- **Hanya dibaca**: folder `backend/` dan `public/` yang lama. Dipakai sebagai contekan "fitur ini dulu kerjanya bagaimana",
  tidak dijalankan dan tidak dicampur. Dihapus di akhir (tetap tersimpan di riwayat Git).

Dosen mengizinkan antarmuka terminal (GUI boleh, tapi opsional). Panduan Proyek Akhir menilai **struktur OOP**, bukan tampilan web.

---

## 1. Konsepnya dulu (bahasa sederhana)

Bayangkan restoran. Pembeli memesan lewat pelayan, pesanan diteruskan ke koki, koki mengambil bahan di gudang.

```
Pengguna → Menu → Service → Repository → Database
```

| Nama | Artinya | Di restoran | Contoh di SORTIK |
|---|---|---|---|
| **Menu** | Menampilkan pilihan, membaca ketikan, mencetak hasil | Pelayan | `OrderMenu` |
| **Service** | Memikirkan aturan bisnis | Koki | `OrderService`: stok cukup? total berapa? |
| **Repository** | Satu-satunya yang menulis SQL | Penjaga gudang | `JdbcOrderRepository` |
| **Entity** | Wadah data | Bahan makanan | `Order`, `Product`, `User` |
| **Interface** | Daftar janji: *apa* yang bisa dilakukan, tanpa *caranya* | Menu restoran | `ProductRepository`: `findById()`, `save()` |

Kenapa pakai interface? Service hanya kenal janjinya (`ProductRepository`), bukan caranya (`JdbcProductRepository`).
Jadi isinya bisa diganti, misalnya dengan data palsu (**stub**) saat modul teman belum jadi, tanpa mengubah Service.
Ini sama persis dengan `Bank` yang hanya kenal `AccountRepository` di praktikum Pertemuan 11.

Kalau nanti ingin GUI, cukup mengganti `Menu` dengan jendela Swing. Service dan Repository tidak berubah.

---

## 2. Teknologi (mengikuti materi kuliah)

Acuan: **Pertemuan 2–11** (class, enkapsulasi, inheritance, interface, SOLID, Collections), **Pertemuan 13** (JDBC, `DBHelper`).
Tanpa Maven, tanpa framework.

| Kebutuhan | Pilihan | Sudah diajarkan? |
|---|---|---|
| Bahasa & editor | **JDK 17**, VS Code + Extension Pack for Java (atau NetBeans) | ✅ |
| Class, interface, abstract, polimorfisme, SOLID, `ArrayList`/`Map` | Java biasa | ✅ Pertemuan 2–11 |
| Database | **JDBC** (`DriverManager`, `PreparedStatement`, `ResultSet`) | ✅ Pertemuan 13 (di kelas MySQL, di sini PostgreSQL) |
| Driver DB | `postgresql-42.x.jar`, ditambahkan manual | ✅ caranya sama dengan Connector/J |
| Input terminal | `Scanner` | dasar Java |
| Baca `.env`, baca/tulis berkas | `java.nio.file.Files` | ❌ baru, kecil |
| Hash sandi | `bcprov-jdk18on.jar` (Bouncy Castle), untuk Argon2id | ❌ baru, hanya Bebe |
| Transaksi JDBC | `setAutoCommit(false)`, `commit()`, `rollback()` | ❌ baru, hanya Fadhil |

Hanya **2 JAR** di `backend-java/lib/`, ikut di-commit supaya versi semua anggota sama.
Bouncy Castle tetap dipakai karena sandi di database sudah berbentuk Argon2id; kalau diganti algoritma lain, akun lama tidak bisa login.

### Dua hal baru yang perlu dipelajari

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
- **Berkas (foto produk, bukti transfer, logo)**: pengguna mengetik lokasi berkas di komputernya, program membaca
  isinya dengan `Files.readAllBytes(path)` lalu menyimpannya ke kolom BYTEA lewat `setBytes()`.
  Untuk melihat berkas, program menyimpannya ke folder `unduhan/`.

---

## 3. Pembagian modul (4 orang)

| # | Modul | Isi fitur | Yang dibedakan lewat class turunan |
|---|---|---|---|
| 1 | **Pengguna & Autentikasi** (Bebe) | Login, daftar, keluar, lupa sandi, batas salah login, kelola pengguna, profil | Hak akses pembeli / staff / admin |
| 2 | **Data Master / Katalog** (Arthur) | Produk, kategori, foto, denah rak, pengaturan toko | Jenis berkas (foto vs bukti), sumber foto (unggahan vs tautan) |
| 3 | **Transaksi** (Fadhil) *(wajib ada)* | Keranjang, checkout, bayar, status, batal, bukti transfer, batal otomatis | Cara bayar, cara ambil barang |
| 4 | **Laporan & Keuangan** (Hapidz) | Pengeluaran, ringkasan keuangan, ekspor laporan | Format laporan (teks, CSV, …) |

**Core (bersama, tidak dihitung nilai individu):** `Main`, `MainMenu`, `Database`, `Env`, `AppException`, `ConsoleIO`, `Menu` (interface).

---

## 4. Struktur proyek

```
backend-java/
  lib/            postgresql-42.x.jar, bcprov-jdk18on.jar
  src/id/ac/polinema/sortik/
    Main.java     ← seperti Main di Bank Mini: membuat semua objek (new) dan menyambungkannya
    core/         Database, Env, AppException, ConsoleIO, Menu
    auth/         (Bebe)   + mail/
    catalog/      (Arthur) + file/, photo/
    order/        (Fadhil) + payment/, delivery/
    report/       (Hapidz) + export/
```

Setiap modul berisi folder yang sama: `entity/`, `repository/`, `service/`, `menu/`, `stub/`.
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
- Galat memakai exception sendiri (seperti `InsufficientBalanceException`), contoh `new AppException("Pesanan tidak ditemukan.")`.
- Entity tanpa SQL. SQL hanya di Repository. Menu tidak menulis SQL dan tidak menghitung aturan.
- Pengguna yang sedang login disimpan di satu objek `Session` (modul auth) dan dioper ke menu lewat constructor.

---

## 5. Rancangan class per modul

### 5.1 Pengguna & Autentikasi (Bebe)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Pembeli`, `Staff`, `Admin`, `JdbcUserRepository`, `AuthService`, `PasswordResetService`, `Session`, `AuthMenu`, `UserMenu` |
| Hierarki | `abstract class User` dengan `bolehLihatSemuaPesanan()`, `bolehKelolaToko()`, `bolehKelolaPengguna()`, `label()`. Turunan: `Pembeli`, `Staff`, `Admin`. Pemanggil cukup `user.bolehKelolaToko()`, tanpa `if (role.equals(...))`. |
| Interface | `MailSender`: `ResendMailSender` (kirim email sungguhan) dan `LogMailSender` (cetak ke terminal, untuk demo) |
| DIP | `PasswordResetService(UserRepository repo, MailSender mailer)` |
| OCP (demo) | Tambah `FakeMailSender` tanpa mengubah `PasswordResetService` |
| Catatan | `UserFactory.fromRow(rs)` satu-satunya tempat `switch (role)`, karena tugasnya memang memilih objek yang dibuat |

### 5.2 Data Master / Katalog (Arthur)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Product`, `Category`, `Floor`/`Shelf`/`Area`, `JdbcProductRepository`, `JdbcCategoryRepository`, `JdbcShelfRepository`, `JdbcStoreRepository`, `ProductService`, `FileService`, `ProductMenu` |
| Hierarki | `abstract class StoredFile` dengan `bolehDilihat(User u)`. Turunan: `FotoProduk` (semua boleh lihat) dan `BuktiTransfer` (hanya pemilik/staff/admin). |
| Interface | `PhotoSource` dengan `url()` dan `bolehDihapus()`: `UploadedPhoto` (berkas unggahan) dan `ExternalPhoto` (tautan `https://`) |
| DIP | `ProductService(ProductRepository repo, FileStorage storage)` |
| Catatan | Harga jual dihitung di `product.hargaJual()`. Berkas disimpan di kolom BYTEA lewat `setBytes()` / `getBytes()`. |
| OCP (demo) | Tambah sumber foto atau jenis berkas baru tanpa mengubah `FileService` |

### 5.3 Transaksi (Fadhil, wajib)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Order`, `OrderItem`, `CartItem`, `JdbcOrderRepository`, `JdbcCartRepository`, `OrderService`, `CartService`, `OrderMenu`, `CartMenu` |
| Interface | `PaymentMethod` dengan `nama()`, `butuhBuktiTransfer()`, `label()`: `TransferPayment` dan `KasirPayment` |
| Hierarki | `abstract class DeliveryMethod` dengan `hitungOngkir(int ongkirToko)` dan `validasiAlamat(String alamat)`: `AmbilDiToko` (ongkir 0) dan `AntarKeAlamat` (pakai ongkir toko, alamat wajib) |
| DIP | `OrderService(OrderRepository, CartRepository, ProductRepository, PaymentMethodRegistry)` |
| Transaksi | Satu checkout = satu transaksi. Semua repository memakai **`Connection` yang sama** (lihat bagian 2). |
| Batal otomatis | `orderService.batalKedaluwarsa()` dipanggil saat aplikasi mulai dan setiap kali menu pesanan dibuka |
| OCP (demo) | Tambah `QrisPayment implements PaymentMethod` dan daftarkan di `Main.java`, tanpa mengubah `OrderService`. ⚠ Kolom `pesanan.bayar` hanya menerima 2 nilai, jadi menyimpan nilai baru butuh perubahan tabel. **Tanya dosen dulu**; kalau tidak boleh, demo cukup lewat stub. |
| Wajib dijaga | Urutan kunci data (`SELECT ... FOR UPDATE`): pengguna → keranjang → produk urut id. Ini yang mencegah stok minus saat 2 orang checkout bersamaan. |

### 5.4 Laporan & Keuangan (Hapidz)

| Syarat | Rancangan |
|---|---|
| Class konkret | `Expense`, `FinanceReport`, `JdbcExpenseRepository`, `FinanceReportService`, `ReportMenu`, `ExpenseMenu` |
| Interface | `ReportExporter` dengan `fileName()`, `render(FinanceReport r)`: `TeksReportExporter` (tampil di terminal) dan `CsvReportExporter` (simpan ke berkas) |
| Hierarki | `abstract class TabularExporter`: `CsvReportExporter` dan `TsvReportExporter` |
| DIP | `ReportMenu(FinanceReportService svc, ExporterRegistry exporters)`, format dipilih dari `Map<String, ReportExporter>` tanpa `switch` |
| Catatan | Hitungan pendapatan, piutang, laba, dan grafik 6 bulan yang dulu ada di `keuangan.js` dipindah ke `FinanceReportService`. Hasilnya dicetak sebagai tabel teks. |
| OCP (demo) | Tambah `HtmlPrintExporter` tanpa mengubah `ReportMenu` |

---

## 6. Perilaku yang harus tetap sama

| Perilaku | Dibuat di |
|---|---|
| Tabel dan data database tidak berubah | semua modul |
| Pengaturan DB dari file `.env` (jangan tulis password di kode) | `core.Env` |
| Galat aturan bisnis → pesan jelas ke pengguna; galat tak terduga → `"Terjadi kesalahan."` (detail tidak dibocorkan) | `Main` / loop menu menangkap `AppException` dan `Exception` |
| Sandi tersimpan sebagai hash Argon2id, verifikasi pakai Bouncy Castle | Modul Pengguna |
| Batas salah login 5x → terkunci (tabel `login_gagal`) | Modul Pengguna |
| Status pesanan hanya maju 1 tahap, harus lunas dulu, maksimal 3 pesanan belum bayar, batal otomatis setelah 2 hari | Modul Transaksi |
| Hak akses: pembeli hanya melihat pesanannya, staff/admin lebih luas | `User.bolehXxx()` |

---

## 7. Contekan: fitur lama ada di file mana

Hanya untuk **dibaca**, supaya tahu fitur yang harus dibuat ulang di Java.

| File lama | Isinya | Dipindah ke |
|---|---|---|
| `backend/src/db.php` | Koneksi DB | Core |
| `backend/src/auth.php`, `backend/src/password-reset.php` | Login, lupa sandi | Pengguna |
| `backend/src/api/kelola.php` | Produk, kategori, pengguna, profil, toko, rak | Dibagi ke Pengguna & Katalog |
| `backend/src/api/katalog.php`, `berkas.php`, `toko.php` | Katalog, berkas, toko | Katalog |
| `backend/src/api/keranjang.php`, `pesanan.php`, `backend/cron/batal_kedaluwarsa.php` | Keranjang, pesanan, batal otomatis | Transaksi |
| `backend/src/api/keuangan.php`, `public/assets/js/toko/keuangan.js` | Pengeluaran, hitungan laporan | Laporan |

Folder `public/` (HTML + JS) berguna untuk melihat **fitur apa saja yang ada di tiap halaman** (admin, staff, user), sebagai daftar menu terminal.

---

## 8. Checklist syarat per mahasiswa

- [ ] Minimal **3 class konkret** di modul sendiri (Core tidak dihitung)
- [ ] **Tidak ada field `public`**
- [ ] **1 hierarki**: 1 induk + 2 turunan dengan `@Override`, dipanggil lewat tipe induk **tanpa `if`/`switch` jenis**
- [ ] **1 interface** dengan 2 implementasi
- [ ] **SRP**: entity / repository / service / menu terpisah; SQL hanya di repository
- [ ] **DIP**: minimal 1 dependensi masuk lewat constructor bertipe interface/abstract
- [ ] **OCP**: siap demo menambah 1 jenis baru tanpa mengubah class pemakai
- [ ] Class **benar-benar dipakai** aplikasi yang berjalan
- [ ] **Dokumen individu** (maks. 2 halaman): class diagram modul + alasan desain
- [ ] **Paham kode sendiri**: tanya jawab 15 poin, bisa diminta mengubah kode langsung

---

## 9. Langkah kerja

1. **Setup proyek (bersama).** `backend-java/` berisi `lib/` (2 JAR) dan `Main.java` yang terhubung ke database lewat `.env`
   lalu menampilkan menu utama.
2. **Core.** `Env`, `Database`, `AppException`, `ConsoleIO` (baca angka/teks/ya-tidak), `Menu` (interface), `MainMenu`.
3. **Sepakati interface antar modul (bersama).** `User` (abstract), `ProductRepository`, `OrderRepository` (bagian baca), `PaymentMethod`.
   Setelah itu tiap orang bisa kerja bersamaan memakai stub.
4. **Kerjakan modul per fitur.** Buat satu fitur, jalankan dan coba di terminal, commit, lanjut fitur berikutnya.
5. **Gabung.** Semua modul masuk `main`, aplikasi jalan penuh. Hapus folder `backend/` dan `public/` lama.
6. **Uji ulang semua fitur**: login 3 peran, CRUD produk, checkout + bayar + status + batal, unggah bukti, laporan.
   Tes rebutan stok: dua thread memanggil `checkout` bersamaan (skrip Java kecil di `tests/`), stok tidak boleh minus.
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
