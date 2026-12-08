# Pembagian Tugas Refactor SORTIK ke OOP

| Nama | Modul | Branch | Tingkat kesulitan |
|---|---|---|---|
| **Bebe** | Pengguna & Autentikasi | `refactor/auth` | ⭐⭐⭐ |
| **Fadhil** | Transaksi | `refactor/order` | ⭐⭐⭐⭐⭐ |
| **Arthur** | Data Master (Katalog) | `refactor/catalog` | ⭐⭐⭐ |
| **Hapidz** | Laporan & Keuangan | `refactor/report` | ⭐⭐ |

> File ini menjawab **siapa mengerjakan apa**, class apa saja, dan syarat nilainya.
> Konsep dan aturan kode: [01-PANDUAN-TEKNIS](01-PANDUAN-TEKNIS.md). Urutan kerja: [03-TIMELINE](03-TIMELINE.md).

---

## Gambaran Besarnya Dulu

Tugas kita: **membuat ulang SORTIK sebagai program Java berbasis terminal (menu teks), dipecah menjadi class.** Hasil akhirnya 100% Java.
Database tetap sama. **Fitur hanya yang penting saja** (lihat "Fitur yang Dibuang" di bawah). Folder `backend/` dan `public/` yang lama hanya dibaca sebagai contekan fitur, lalu dihapus di akhir.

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
- ✅ **Tabel database tidak berubah.** Kolom milik fitur yang dibuang (misalnya `rak_kode`, `logo`) dibiarkan saja, tidak dihapus.

---

## Alur Demo Utama (wajib jalan di akhir)

```
login → lihat produk → keranjang → checkout → bayar → ubah status → laporan keuangan
```

Fitur yang tidak ada di alur ini dan tidak dibutuhkan untuk syarat OOP **dibuang** supaya proyek selesai tepat waktu.

## Fitur yang Dibuang

| Fitur lama | Alasan dibuang |
|---|---|
| Denah rak (lantai, rak, area) | Paling rumit (kunci tabel, cek rak berisi barang), tidak dipakai modul lain |
| Logo toko, gambar QRIS, kelola rekening | Hanya tampilan web, di terminal tidak berguna |
| Katalog publik tanpa login | Cukup lihat produk setelah login |
| Edit profil pengguna | Tidak ada di alur demo |
| Kirim email sungguhan (Resend) | Butuh API key + HTTP; diganti cetak ke terminal / tulis berkas |
| Pembayaran QRIS sungguhan | Kolom `bayar` hanya menerima 2 nilai; `QrisPayment` cukup untuk demo OCP lewat stub |
| Edit pengeluaran | Cukup tambah dan hapus |
| Grafik 6 bulan | Diganti tabel teks per bulan |
| Banyak foto per produk | Cukup 1 foto (foto utama) |

---

## Interface Penghubung (disepakati di Fase 0)

Ditulis **duluan oleh pemiliknya** (isi method saja), supaya teman bisa langsung memakai stub.

| Yang dibuat | Pemilik | Dipakai |
|---|---|---|
| `User` (abstract) + `Session` | Bebe | semua modul |
| `Product` (entity) + `ProductRepository` (interface) | Arthur | Fadhil |

`FileService` milik Arthur juga dipakai Fadhil (bukti transfer), tapi tidak perlu di Fase 0: Fadhil mengerjakan unggah bukti **paling akhir**, saat `FileService` sudah jadi.
Hapidz **tidak menunggu siapa pun**: laporan membaca tabel `pesanan` langsung lewat `JdbcFinanceRepository` miliknya sendiri, dan data contohnya sudah ada di `seed.sql`.

> 💡 **Stub** = class pura-pura yang mengimplementasikan interface, isinya data palsu (misalnya `StubProductRepository implements ProductRepository`, simpan di package `stub` modulmu, isinya `ArrayList`/`LinkedHashMap` seperti `InMemoryAccountRepository` di Pertemuan 11).
> Gunanya: kamu bisa tes modulmu walaupun modul teman belum selesai. Panduan dosen juga bilang nilai individu **tidak dipotong** kalau modulmu jalan dengan stub.

---

## 👤 Bebe: Pengguna & Autentikasi

**Fitur yang dibuat:** login, daftar, keluar, `Session`, batas salah login 5x, lupa sandi (token dicetak, tanpa email sungguhan), kelola pengguna oleh admin (lihat, ubah peran, hapus).
*Contekan:* `backend/src/auth.php`, `backend/src/password-reset.php`, bagian pengguna di `backend/src/api/kelola.php`.

**Class yang dibuat:**
- `User` (abstract), turunannya `Pembeli`, `Staff`, `Admin` ⭐ *hierarki*
- `UserFactory`: membuat objek yang tepat dari kolom `role`
- `Session`: pengguna yang sedang login
- `UserRepository` (interface) + `JdbcUserRepository`: semua SQL tabel `pengguna` dan `login_gagal`
- `AuthService`: login, daftar, batas percobaan
- `PasswordResetService`: lupa sandi
- `MailSender` (interface), implementasinya `LogMailSender` (cetak ke terminal) dan `FileMailSender` (tulis ke berkas `email/`) ⭐ *interface*
- `AuthMenu` (login/daftar/lupa sandi), `UserMenu` (kelola pengguna)

**Ide utamanya:**
Jangan menulis `if (role.equals("pembeli"))` di mana-mana. Setiap peran jadi class turunan `User` yang menjawab sendiri:
```java
user.bolehLihatSemuaPesanan();   // Pembeli: false, Staff/Admin: true
user.bolehKelolaPengguna();      // hanya Admin: true
```
Method di `User`: `bolehLihatSemuaPesanan()`, `bolehKelolaToko()`, `bolehKelolaPengguna()`, `label()`.
`UserFactory.fromRow(rs)` adalah **satu-satunya** tempat `switch (role)`, karena tugasnya memang memilih objek yang dibuat.

**DIP:** `PasswordResetService(UserRepository repo, MailSender mailer)`

**Demo OCP:** tambah class `FakeMailSender` baru tanpa mengubah `PasswordResetService`.

**⚠ Hati-hati:**
- `User` dan `Session` dipakai semua modul, jadi **tulis kerangkanya paling awal** (Fase 0).
- Sandi di database berbentuk hash Argon2id. Pakai Argon2 dari Bouncy Castle (`bcprov-jdk18on.jar`) supaya akun yang sudah ada tetap bisa login.
- Tidak ada cookie. Pengguna yang login disimpan di objek `Session` selama program berjalan.

**Tes (jalankan di terminal):** login 3 peran, daftar akun baru, salah password 5x (harus terkunci), lupa sandi (token tercetak, sandi bisa diganti), admin ubah peran/hapus pengguna.

---

## 👤 Fadhil: Transaksi

**Fitur yang dibuat:** keranjang, checkout, konfirmasi bayar, ubah status, batal, unggah bukti transfer, batal otomatis (`batalKedaluwarsa()` dipanggil saat aplikasi mulai dan setiap menu pesanan dibuka).
*Contekan:* `backend/src/api/pesanan.php`, `backend/src/api/keranjang.php`, `backend/cron/batal_kedaluwarsa.php`.

**Class yang dibuat:**
- `Order`, `OrderItem`, `CartItem`: entity
- `OrderRepository`, `CartRepository` (interface) + `JdbcOrderRepository`, `JdbcCartRepository`: semua SQL pesanan & keranjang
- `OrderService`: checkout, bayar, maju status, batal, batal otomatis
- `CartService`
- `PaymentMethod` (interface), implementasinya `TransferPayment` dan `KasirPayment` ⭐ *interface*
- `DeliveryMethod` (abstract), turunannya `AmbilDiToko` dan `AntarKeAlamat` ⭐ *hierarki*
- `OrderMenu`, `CartMenu`
- Unggah bukti transfer: pengguna mengetik lokasi berkas, lalu disimpan lewat `FileService` milik Arthur

**Ide utamanya:**
- Boleh unggah bukti atau tidak? Tanya objeknya: `payment.butuhBuktiTransfer()` (Transfer: `true`, Kasir: `false`)
- Berapa ongkirnya? `delivery.hitungOngkir(ongkirToko)` (Ambil di toko: 0, Antar: ongkir toko)
- `DeliveryMethod` punya `hitungOngkir(int ongkirToko)` dan `validasiAlamat(String alamat)` (Antar: alamat wajib diisi)
- `PaymentMethod` punya `nama()`, `butuhBuktiTransfer()`, `label()`

**DIP:** `OrderService(OrderRepository, CartRepository, ProductRepository, PaymentMethodRegistry)`. Semua masuk lewat **constructor**.

**Demo OCP:** tambah `QrisPayment` dan daftarkan di `Main.java` tanpa mengubah `OrderService`. Karena kolom `bayar` hanya menerima 2 nilai, demonya memakai `StubOrderRepository` (tidak disimpan ke database).

**⚠ Hati-hati (modul paling sulit):**
- **Jangan ubah urutan penguncian data** (`FOR UPDATE`): pengguna → keranjang → produk urut id. Ini yang mencegah stok minus kalau 2 orang checkout bersamaan.
- Satu checkout = satu transaksi DB, walaupun memakai beberapa repository. Di JDBC artinya semua repository harus memakai **`Connection` yang sama** (`setAutoCommit(false)` → `commit()`/`rollback()`).
- Butuh data produk dari Arthur. Pakai **stub `ProductRepository`** dulu.
- Aturan yang harus tetap sama: status hanya maju 1 tahap, harus lunas dulu, maksimal 3 pesanan belum bayar, batal otomatis setelah 2 hari.

**Tes:** tambah keranjang, checkout ambil & antar, unggah bukti, staff konfirmasi bayar, ubah status sampai Selesai, batal oleh pembeli/toko.
*Opsional kalau sempat:* tes rebutan stok (2 thread memanggil `checkout` bersamaan, stok tidak boleh minus).

---

## 👤 Arthur: Data Master (Katalog)

**Fitur yang dibuat:** produk, kategori, 1 foto per produk (unggahan atau tautan), simpan berkas ke database & ambil ke folder `unduhan/`, pengaturan toko (ongkir + tampilkan rekening).
*Contekan:* bagian produk/kategori/foto/toko di `backend/src/api/kelola.php`, serta `katalog.php`, `berkas.php`, `toko.php`.

**Class yang dibuat:**
- `Product`, `Category`, `Store`: entity
- `ProductRepository`, `CategoryRepository`, `StoreRepository` (interface) + implementasi `Jdbc...`-nya
- `ProductService`, `FileService`
- `StoredFile` (abstract), turunannya `FotoProduk` dan `BuktiTransfer` ⭐ *hierarki*
- `PhotoSource` (interface), implementasinya `UploadedPhoto` dan `ExternalPhoto` ⭐ *interface*
- `ProductMenu`, `CategoryMenu`, `StoreMenu`

**Ide utamanya:**
- Siapa boleh melihat berkas? `file.bolehDilihat(user)`. Foto: semua boleh. Bukti transfer: hanya pemilik/staff/admin.
- Foto unggahan atau tautan luar? `photo.url()` dan `photo.bolehDihapus()` menjawab sendiri, tanpa cek teks alamat.
- Harga jual dihitung di `product.hargaJual()`.
- Berkas disimpan di tabel `berkas` (kolom BYTEA), di JDBC pakai `setBytes()` / `getBytes()`.

**DIP:** `ProductService(ProductRepository repo, FileStorage storage)`

**Demo OCP:** tambah jenis sumber foto atau jenis berkas baru tanpa mengubah `FileService`.

**⚠ Hati-hati:**
- Fadhil butuh `Product` + `ProductRepository` darimu, jadi **buat interface-nya duluan** (Fase 0).
- Logika `stokLama` di edit produk jangan sampai hilang (yang diterapkan hanya selisih stoknya).
- Kolom `rak_kode` di produk cukup ditampilkan apa adanya, tidak perlu diedit.

**Tes:** tambah/edit/hapus produk dengan foto unggahan & tautan, tambah/hapus kategori, unduh foto ke `unduhan/`, ubah ongkir toko.

---

## 👤 Hapidz: Laporan & Keuangan

**Fitur yang dibuat:** tambah/lihat/hapus pengeluaran, dan **hitungan laporan pindah dari JS tampilan ke Java** (pendapatan, piutang, pengeluaran, laba, tabel per bulan, ekspor), dicetak sebagai tabel teks di terminal.
*Contekan:* `backend/src/api/keuangan.php`, `public/assets/js/toko/keuangan.js`.

**Class yang dibuat:**
- `Expense`: entity pengeluaran
- `FinanceReport`: hasil ringkasan (pendapatan, piutang, pengeluaran, laba)
- `ExpenseRepository`, `FinanceRepository` (interface) + implementasi `Jdbc...`-nya (SQL baca tabel `pesanan` dan `pengeluaran`)
- `FinanceReportService`: tempat hitung-hitungannya
- `ReportExporter` (interface), implementasinya `TeksReportExporter` (tampil di terminal) dan `CsvReportExporter` (simpan ke berkas) ⭐ *interface*
- `TabularExporter` (abstract), turunannya `CsvReportExporter` dan `TsvReportExporter` ⭐ *hierarki*
- `ReportMenu`, `ExpenseMenu`

**Ide utamanya:**
- Menu laporan menawarkan format: tampil di layar, simpan CSV, atau simpan TSV.
- Format dipilih dari `Map<String, ReportExporter>`, **tanpa `switch (format)`**.
- Hitungan yang dulu ada di `keuangan.js` pindah ke `FinanceReportService`.
- Data pesanan dibaca langsung oleh `JdbcFinanceRepository`, jadi tidak menunggu modul Transaksi.

**DIP:** `ReportMenu(FinanceReportService svc, ExporterRegistry exporters)`

**Demo OCP:** tambah `HtmlPrintExporter` (atau format lain) tanpa mengubah `ReportMenu`.

**⚠ Hati-hati:**
- Fitur pengeluaran saja terlalu kecil, jadi **harus memindahkan hitungan dari JS** supaya syarat 3 class, hierarki, dan interface terpenuhi.
- Angka hasil Java harus **sama** dengan aplikasi lama. Catat angkanya dulu sebagai kunci jawaban.
- Modul paling ringan, jadi kalau sudah selesai **bantu membuat class diagram kelompok**.

**Tes:** tambah/hapus pengeluaran, angka ringkasan sama dengan sebelum refactor, tabel per bulan, simpan CSV dan TSV.

---

## Checklist Pribadi (semua orang)

- [ ] Minimal 3 class konkret di modulku (Core tidak dihitung)
- [ ] Tidak ada field `public`
- [ ] 1 hierarki: 1 induk + 2 turunan dengan `@Override`, dipanggil lewat tipe induk tanpa `if`/`switch` jenis
- [ ] 1 interface + 2 class yang mengimplementasikan
- [ ] SRP: entity / repository / service / menu terpisah, SQL hanya di Repository
- [ ] DIP: minimal 1 dependensi masuk lewat constructor (tipe interface/abstract)
- [ ] OCP: sudah latihan demo menambah 1 jenis baru tanpa mengubah class pemakai
- [ ] Class-ku benar-benar dipakai di aplikasi, bukan cuma ada
- [ ] Dokumen individu maks 2 halaman: class diagram modul + alasan desain
- [ ] **Paham kodeku sendiri**: tanya jawab bernilai 15 poin dan bisa disuruh mengubah kode langsung

## Tugas Bersama di Akhir
- Class diagram kelompok (PNG/PDF)
- Aplikasi bisa jalan utuh untuk demo (alur demo utama)
- Commit dan PR merata dari 4 orang (lihat [04-ATURAN-GITHUB](04-ATURAN-GITHUB.md))
