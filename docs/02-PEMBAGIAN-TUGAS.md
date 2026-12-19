# Pembagian Tugas dan Isi Kode Final

| Nama | Modul | Package | Branch |
|---|---|---|---|
| **Bintang Aura Aprilian** | Pengguna & Autentikasi | `auth` | `refactor/auth` |
| **Attaqi Fadhil Arifianto** | Transaksi | `order` | `refactor/order` |
| **Averose Arthur** | Data Master (Katalog) | `catalog` | `refactor/catalog` |
| **Hafidz Azki** | Laporan & Keuangan | `report` | `refactor/report` |

> File ini menjelaskan **isi tiap modul di kode final** (`backend-java/`). Konsep dan aturan kode: [01-PANDUAN-TEKNIS](01-PANDUAN-TEKNIS.md). Gambar semua class: [class diagram kelompok](diagram/class-diagram-kelompok.png).

---

## Gambaran besar

SORTIK dibuat ulang sebagai **program Java berbasis terminal**, dipecah menjadi class. Database tetap sama. Ini refactor sebagian: hanya fitur yang dipakai di alur demo yang dipindah ke Java.

Alur satu aksi: **Pengguna → Menu → Service → Repository → Database.**

| Jenis class | Tugasnya | Contoh |
|---|---|---|
| **Entity** | Wadah data | `Product`, `Order`, `User` |
| **Repository** | Tempat semua SQL. Berupa interface + implementasi JDBC | `ProductRepository` → `JdbcProductRepository` |
| **Service** | Tempat aturan bisnis | `OrderService` |
| **Menu** | Menampilkan pilihan, membaca ketikan, mencetak hasil | `OrderMenu` |

Aturan yang dipakai di semua modul:
- Tidak ada field `public`. Semua `private`, diisi lewat constructor, dibaca lewat getter.
- SQL hanya ada di Repository. Menu tidak menulis SQL.
- Tabel database tidak diubah. Kolom milik fitur yang tidak ikut dibiarkan saja.

## Alur demo

```
login → lihat produk → keranjang → checkout → konfirmasi bayar → majukan status → laporan keuangan
```

Sudah diuji jalan dengan akun `budi@sortik.id` (pembeli) dan `staff@sortik.id` (staff).

## Fitur yang tidak ikut

| Fitur lama | Alasan |
|---|---|
| Denah rak (lantai, rak, area) | Paling rumit dan tidak dipakai modul lain. Kode rak produk hanya ditampilkan |
| Logo toko, gambar QRIS, kelola rekening, menu toko | Hanya tampilan web |
| Katalog publik tanpa login | Cukup lihat produk setelah login |
| Edit profil dan kelola pengguna oleh admin | Tidak ada di alur demo |
| Kirim email sungguhan | Butuh API key dan HTTP |
| Pembayaran QRIS sungguhan | Kolom `bayar` hanya menerima 2 nilai. `QrisPayment` dipakai untuk demo OCP lewat stub |
| Upload foto dan bukti transfer | Foto cukup tautan HTTPS, staff cukup konfirmasi bayar |
| Banyak foto per produk | Cukup 1 foto utama |
| Batal pesanan (manual dan otomatis 2 hari), batas 3 pesanan belum bayar | Tidak ada di alur demo |
| Kelola pengeluaran, ekspor CSV/TSV, grafik dan tabel per bulan | Laporan cukup total pendapatan, pengeluaran, laba |
| GUI Swing | Cukup terminal |

---

## 👤 Bintang Aura Aprilian: Pengguna & Autentikasi (`auth`)

**Fitur:** login, daftar akun pembeli, lupa kata sandi, batas salah login 5 kali (dikunci 60 detik), `Session` selama program berjalan.

| Class | Peran |
|---|---|
| `User` (abstract) → `Pembeli`, `Staff`, `Admin` | Hierarki peran. Tiap turunan menjawab `bolehLihatSemuaPesanan()` dan `label()` sendiri |
| `UserFactory` | Satu-satunya tempat `switch (role)`, memilih objek yang dibuat dari kolom `role` |
| `Session` | Pengguna yang sedang login, dioper ke menu lewat constructor |
| `UserRepository` → `JdbcUserRepository` | SQL tabel `pengguna` dan `login_gagal` |
| `PasswordHasher` → `Argon2PasswordHasher` | Hash Argon2id dengan Bouncy Castle, supaya akun lama tetap bisa login |
| `AuthService`, `PasswordResetService` | Aturan login, daftar, ganti kata sandi |
| `AuthMenu`, `LoginMenu`, `RegisterMenu`, `ResetPasswordMenu` | Menu sebelum login |

**DIP:** `AuthService(UserRepository, PasswordHasher)`.

## 👤 Attaqi Fadhil Arifianto: Transaksi (`order`)

**Fitur:** keranjang, checkout (ambil di toko atau antar), lihat pesanan, konfirmasi bayar, majukan status sampai Selesai.

| Class | Peran |
|---|---|
| `Order`, `OrderItem`, `CartItem` | Entity |
| `OrderRepository` → `JdbcOrderRepository`, `StubOrderRepository` | SQL pesanan. Checkout dalam satu transaksi DB (`commit`/`rollback`) |
| `CartRepository` → `JdbcCartRepository` | SQL keranjang |
| `OrderService`, `CartService` | Keranjang tidak kosong, stok cukup, status hanya maju satu tahap setelah lunas |
| `DeliveryMethod` (abstract) → `AmbilDiToko`, `AntarKeAlamat` | Hierarki: `hitungOngkir()` dan `validasiAlamat()` tanpa `if` |
| `PaymentMethod` → `KasirPayment`, `TransferPayment`, `QrisPayment` | Interface metode bayar |
| `OrderMenu`, `CartMenu` | Menu |

**DIP:** `OrderService(OrderRepository, CartRepository, ProductRepository)`. `OrderMenu` menerima daftar `DeliveryMethod` dan `PaymentMethod` lewat constructor.

**Demo OCP (sudah diuji):** ubah 2 baris di `Main.java`, tanpa menyentuh `OrderService` dan `OrderMenu`:

```java
OrderRepository orderRepository = new StubOrderRepository();   // sebelumnya new JdbcOrderRepository()
List<PaymentMethod> payments = List.of(new KasirPayment(), new TransferPayment(), new QrisPayment());
```

Saat checkout, "QRIS" muncul sebagai pilihan ke-3. Stub dipakai karena kolom `bayar` di database hanya menerima dua nilai. Setelah demo, kembalikan kedua baris itu.

## 👤 Averose Arthur: Data Master / Katalog (`catalog`)

**Fitur:** lihat produk dan kategori. Staff/admin bisa menambah, mengedit, dan menghapus produk serta kategori. Foto produk berupa satu tautan HTTPS.

| Class | Peran |
|---|---|
| `Product`, `Category` | Entity. Harga setelah diskon dihitung di `Product.hargaJual()` |
| `ProductRepository` → `JdbcProductRepository` | SQL produk, juga dipakai modul Transaksi |
| `CategoryRepository` → `JdbcCategoryRepository` | SQL kategori |
| `ProductService`, `CategoryService` | Validasi data produk dan kategori |
| `ProductMenu`, `CategoryMenu` | Menu |

**DIP:** `ProductService(ProductRepository)`, `CategoryService(CategoryRepository)`.

## 👤 Hafidz Azki: Laporan & Keuangan (`report`)

**Fitur:** laporan keuangan di terminal (pendapatan, pengeluaran, laba). Menunya hanya muncul untuk staff/admin.

| Class | Peran |
|---|---|
| `FinanceReport` | Entity hasil ringkasan |
| `FinanceRepository` → `JdbcFinanceRepository` | SQL baca tabel `pesanan` dan `pengeluaran` |
| `FinanceReportService` | Menyusun laporan |
| `ReportExporter` → `TeksReportExporter` | Mencetak laporan ke terminal |
| `ReportMenu` | Menu |

**DIP:** `ReportMenu(FinanceReportService, ReportExporter)`.

---

## Checklist pribadi (semua orang)

Status di kode final:

| Syarat dosen | Auth | Transaksi | Katalog | Laporan |
|---|---|---|---|---|
| 3 class konkret | ✅ | ✅ | ✅ | ✅ |
| Tidak ada field `public` | ✅ | ✅ | ✅ | ✅ |
| Hierarki 1 induk + 2 turunan | ✅ `User` | ✅ `DeliveryMethod` | ⬜ | ⬜ |
| 1 interface + 2 implementasi | ⬜ | ✅ `PaymentMethod` | ⬜ | ⬜ |
| SRP (SQL hanya di repository) | ✅ | ✅ | ✅ | ✅ |
| DIP lewat constructor | ✅ | ✅ | ✅ | ✅ |
| Demo OCP | ⬜ | ✅ `QrisPayment` | ⬜ | ⬜ |
| Dokumen individu maks 2 halaman | | ✅ | | |

Yang ⬜ belum ada di kode dan dibiarkan apa adanya. Tiap orang tetap harus paham kodenya sendiri, karena tanya jawab bernilai 15 poin dan dosen bisa meminta mengubah kode langsung.

## Tugas bersama

- [x] Class diagram kelompok: [diagram/class-diagram-kelompok.png](diagram/class-diagram-kelompok.png)
- [x] Aplikasi jalan utuh untuk alur demo
- [x] Folder PHP dan HTML lama dihapus, database dipindah ke `db/`
- [ ] Commit dan PR merata dari 4 orang (lihat [04-ATURAN-GITHUB](04-ATURAN-GITHUB.md))
