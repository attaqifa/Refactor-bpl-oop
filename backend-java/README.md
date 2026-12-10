# backend-java

Program terminal SORTIK versi Java (menu teks). Satu folder = satu package. Konsep dan aturan kode: [docs/01-PANDUAN-TEKNIS](../docs/01-PANDUAN-TEKNIS.md).

```
backend-java/
  lib/                       JAR dari luar (lihat di bawah)
  src/id/ac/polinema/sortik/
    Main.java                titik mulai: membuat semua objek dan menyambungkannya, lalu membuka MainMenu
    core/                    dipakai semua modul: Database, Env, AppException, ConsoleIO, Menu
    auth/      (Bebe)        login & pengguna
    catalog/   (Arthur)      produk, kategori, foto, toko
    order/     (Fadhil)      keranjang & pesanan
    report/    (Hapidz)      pengeluaran & laporan
```

Isi setiap modul selalu sama, jadi gampang dicari:

| Folder | Isinya | Contoh |
|---|---|---|
| `entity/` | Wadah data | `Order`, `OrderItem` |
| `repository/` | Interface + class yang menulis SQL | `OrderRepository`, `JdbcOrderRepository` |
| `service/` | Aturan bisnis | `OrderService` |
| `menu/` | Tampilkan pilihan, baca ketikan (`Scanner`), cetak hasil | `OrderMenu` |
| `stub/` | Data palsu untuk tes kalau modul teman belum jadi | `StubProductRepository` |

Folder tambahan untuk hierarki/interface (bahan nilai OOP):

| Folder | Isinya |
|---|---|
| `auth/mail/` | `MailSender`, `LogMailSender`, `FileMailSender` |
| `catalog/file/` | `StoredFile`, `FotoProduk`, `BuktiTransfer` |
| `catalog/photo/` | `PhotoSource`, `UploadedPhoto`, `ExternalPhoto` |
| `order/payment/` | `PaymentMethod`, `TransferPayment`, `KasirPayment` |
| `order/delivery/` | `DeliveryMethod`, `AmbilDiToko`, `AntarKeAlamat` |
| `report/export/` | `ReportExporter`, `TeksReportExporter`, `CsvReportExporter`, `TsvReportExporter` |

Baris pertama file Java harus sesuai foldernya, misalnya file di `order/service/`:

```java
package id.ac.polinema.sortik.order.service;
```

## Modul Katalog (Arthur)

Setelah login, menu katalog menyediakan lihat/tambah/edit/hapus produk, unduh foto unggahan,
kelola kategori, dan lihat informasi toko/rekening. Pengubahan toko hanya untuk admin;
produk dan kategori hanya dapat dikelola staff/admin.

Produk menyimpan satu foto utama. Foto dapat berupa tautan HTTPS atau berkas JPG, PNG,
dan WebP maksimal 2 MB. Unggahan disimpan sebagai BYTEA di tabel `berkas`, bukan di disk;
unduhan disimpan ke `unduhan/`. Saat mengedit produk, perubahan stok diterapkan sebagai
selisih dari stok saat form dibuka supaya checkout yang bersamaan tidak tertimpa.
Kolom `rak_kode` hanya ditampilkan, tidak diedit.

Rancangan dan alasan pemisahan class: [docs/ARTHUR-KATALOG](../docs/ARTHUR-KATALOG.md).

## lib/

Dua JAR sudah ikut di-commit, tidak perlu mengunduh lagi (NetBeans: *Libraries → Add JAR/Folder*):

- `postgresql-42.x.jar` (driver database)
- `bcprov-jdk18on-1.x.jar` (hash sandi Argon2id, hanya untuk modul auth)

## Menjalankan tanpa IDE

Pastikan `.env` sudah ada (lihat [README root](../README.md#mulai-cepat)). Dari folder `backend-java/` (PowerShell):

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" id.ac.polinema.sortik.Main
```

File `.gitkeep` hanya supaya folder kosong ikut ter-upload ke GitHub. Boleh dihapus setelah folder berisi file Java.
