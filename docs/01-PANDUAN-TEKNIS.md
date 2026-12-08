# Panduan Teknis

> Dokumen ini menjelaskan **cara berpikir dan aturan kode**. Siapa mengerjakan apa ada di [02-PEMBAGIAN-TUGAS](02-PEMBAGIAN-TUGAS.md), urutan kerja di [03-TIMELINE](03-TIMELINE.md), aturan Git di [04-ATURAN-GITHUB](04-ATURAN-GITHUB.md).

**Hasil akhirnya 100% Java, berupa program terminal (menu teks).** SORTIK ditulis ulang dalam Java berbasis class, di folder `backend-java/`.

- **Tetap**: database PostgreSQL (tabel dan data sama) dan fitur inti toko.
- **Dibuang**: fitur yang tidak ada di alur demo dan tidak dibutuhkan untuk syarat OOP. Daftarnya di [02-PEMBAGIAN-TUGAS](02-PEMBAGIAN-TUGAS.md#fitur-yang-dibuang).
- **Baru**: seluruh kode ditulis dalam Java. Tampilannya menu di terminal, bukan halaman web.
- **Hanya dibaca**: folder `backend/` dan `public/` yang lama. Dipakai sebagai contekan "fitur ini dulu kerjanya bagaimana", tidak dijalankan dan tidak dicampur. Dihapus di akhir (tetap tersimpan di riwayat Git).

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
- **Berkas (foto produk, bukti transfer)**: pengguna mengetik lokasi berkas di komputernya, program membaca
  isinya dengan `Files.readAllBytes(path)` lalu menyimpannya ke kolom BYTEA lewat `setBytes()`.
  Untuk melihat berkas, program menyimpannya ke folder `unduhan/`.

---

## 3. Struktur proyek dan aturan menulis kode

Peta folder lengkap dan cara kompilasi ada di [backend-java/README.md](../backend-java/README.md). Intinya: satu folder = satu package, tiap modul punya `entity/`, `repository/`, `service/`, `menu/`, `stub/`.

`Main.java` bertugas membuat semua objek (`new`) dan menyambungkannya, seperti `Main` di Bank Mini. Hanya `Main` yang boleh tahu class konkret.

**Core (bersama, tidak dihitung nilai individu):** `Main`, `MainMenu`, `Database`, `Env`, `AppException`, `ConsoleIO`, `Menu` (interface).

Aturan menulis kode:
- **Nama interface bersih, nama implementasi menyebut caranya.** `ProductRepository` → `JdbcProductRepository`, stub-nya `StubProductRepository` (isi `ArrayList`/`LinkedHashMap`, seperti `InMemoryAccountRepository`).
- Repository **tidak** dibuat generik (`Repository<T>`), sesuai saran jobsheet.
- Semua field `private`, diisi lewat constructor, dibaca lewat getter. Entity punya `static fromRow(ResultSet rs)` seperti Pertemuan 13.
- Galat memakai exception sendiri (seperti `InsufficientBalanceException`), contoh `new AppException("Pesanan tidak ditemukan.")`.
- Entity tanpa SQL. SQL hanya di Repository. Menu tidak menulis SQL dan tidak menghitung aturan.
- Pengguna yang sedang login disimpan di satu objek `Session` (modul auth) dan dioper ke menu lewat constructor.

---

## 4. Perilaku yang harus tetap sama

| Perilaku | Dibuat di |
|---|---|
| Tabel dan data database tidak berubah (kolom fitur yang dibuang dibiarkan) | semua modul |
| Pengaturan DB dari file `.env` (jangan tulis password di kode) | `core.Env` |
| Galat aturan bisnis → pesan jelas ke pengguna; galat tak terduga → `"Terjadi kesalahan."` (detail tidak dibocorkan) | `MainMenu` menangkap `AppException` dan `Exception` |
| Sandi tersimpan sebagai hash Argon2id, verifikasi pakai Bouncy Castle | Modul Pengguna |
| Batas salah login 5x → terkunci (tabel `login_gagal`) | Modul Pengguna |
| Status pesanan hanya maju 1 tahap, harus lunas dulu, maksimal 3 pesanan belum bayar, batal otomatis setelah 2 hari | Modul Transaksi |
| Hak akses: pembeli hanya melihat pesanannya, staff/admin lebih luas | `User.bolehXxx()` |

---

## 5. Contekan: fitur lama ada di file mana

Hanya untuk **dibaca**, supaya tahu fitur yang harus dibuat ulang di Java.

| File lama | Isinya | Dipindah ke |
|---|---|---|
| `backend/src/db.php` | Koneksi DB | Core |
| `backend/src/auth.php`, `backend/src/password-reset.php` | Login, lupa sandi | Pengguna |
| `backend/src/api/kelola.php` | Produk, kategori, pengguna, toko (bagian profil & rak tidak dipakai) | Dibagi ke Pengguna & Katalog |
| `backend/src/api/katalog.php`, `berkas.php`, `toko.php` | Katalog, berkas, toko | Katalog |
| `backend/src/api/keranjang.php`, `pesanan.php`, `backend/cron/batal_kedaluwarsa.php` | Keranjang, pesanan, batal otomatis | Transaksi |
| `backend/src/api/keuangan.php`, `public/assets/js/toko/keuangan.js` | Pengeluaran, hitungan laporan | Laporan |

Folder `public/` (HTML + JS) berguna untuk melihat **fitur apa saja yang ada di tiap halaman** (admin, staff, user), sebagai daftar menu terminal.

---

## 6. Syarat nilai

Syarat per mahasiswa (3 class konkret, hierarki, interface, SRP, DIP, OCP, dokumen, tanya jawab) ada di **checklist** [02-PEMBAGIAN-TUGAS](02-PEMBAGIAN-TUGAS.md#checklist-pribadi-semua-orang).

**Pembobotan:**
- **Kelompok (40)**: class diagram 10, aplikasi berjalan 15, commit/PR merata 10, demo 5.
- **Individu (60)**: pewarisan & polimorfisme 10, interface 10, enkapsulasi 5, SRP+DIP 10, OCP 5, dokumentasi 5, tanya jawab 15.
- Design pattern tambahan (Factory, Registry) **tidak menambah nilai**, tapi boleh dipakai.
