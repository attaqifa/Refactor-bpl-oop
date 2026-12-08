# backend-java

Program terminal SORTIK versi Java (menu teks). Satu folder = satu package.

```
backend-java/
  lib/                       JAR dari luar (lihat di bawah)
  src/id/ac/polinema/sortik/
    Main.java                titik mulai: membuat semua objek dan menyambungkannya, lalu membuka MainMenu
    core/                    dipakai semua modul: Database, Env, AppException, ConsoleIO, Menu
    auth/      (Bebe)        login & pengguna
    catalog/   (Arthur)      produk, kategori, rak, toko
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

## lib/

Unduh JAR berikut lalu taruh di `lib/` (NetBeans: *Libraries → Add JAR/Folder*):

- `postgresql-42.x.jar` (driver database)
- `bcprov-jdk18on-1.x.jar` (hash sandi Argon2id, hanya untuk modul auth)

## Menjalankan tanpa IDE

Dari folder `backend-java/` (PowerShell):

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" id.ac.polinema.sortik.Main
```

File `.gitkeep` hanya supaya folder kosong ikut ter-upload ke GitHub. Boleh dihapus setelah folder berisi file Java.
