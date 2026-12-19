# backend-java

Program terminal SORTIK versi Java. Satu folder sama dengan satu package. Konsep dan aturan kode ada di [docs/01-PANDUAN-TEKNIS](../docs/01-PANDUAN-TEKNIS.md).

```
backend-java/
  lib/                       JAR dari luar
  src/id/ac/polinema/sortik/
    Main.java                membuat semua objek, menyambungkannya, lalu membuka menu
    core/                    dipakai semua modul: Database, Env, AppException, ConsoleIO, Menu, MainMenu
    auth/      login, daftar, lupa kata sandi
    catalog/   produk dan kategori
    order/     keranjang dan pesanan
    report/    laporan keuangan
```

Pemilik tiap modul ada di [README root](../README.md#tim).

Isi tiap modul mengikuti pola yang sama:

| Folder | Isinya | Contoh |
|---|---|---|
| `entity/` | Wadah data | `Order`, `Product`, `User` |
| `repository/` | Interface + class yang menulis SQL | `OrderRepository`, `JdbcOrderRepository` |
| `service/` | Aturan bisnis | `OrderService` |
| `menu/` | Menampilkan pilihan, membaca ketikan, mencetak hasil | `OrderMenu` |

Folder tambahan:

| Folder | Isinya |
|---|---|
| `order/payment/` | `PaymentMethod` (interface), `KasirPayment`, `TransferPayment`, `QrisPayment` |
| `order/delivery/` | `DeliveryMethod` (abstract), `AmbilDiToko`, `AntarKeAlamat` |
| `order/stub/` | `StubOrderRepository`: pesanan di memori, untuk demo OCP |
| `report/export/` | `ReportExporter` (interface), `TeksReportExporter` |

## Menu setelah login

| Menu | Pembeli | Staff/Admin |
|---|---|---|
| Katalog produk | lihat | lihat, tambah, edit, hapus |
| Kategori produk | lihat | lihat, tambah, ubah, hapus |
| Keranjang | lihat, tambah, ubah, hapus | sama |
| Pesanan | lihat pesanan sendiri, checkout | lihat semua, konfirmasi bayar, majukan status |
| Laporan keuangan | tidak muncul | pendapatan, pengeluaran, laba |

## lib/

Dua JAR ikut di-commit supaya versi semua anggota sama (NetBeans: *Libraries → Add JAR/Folder*):

- `postgresql-42.x.jar`: driver database
- `bcprov-jdk18on-1.x.jar`: hash kata sandi Argon2id (modul auth)

## Menjalankan

Pastikan `.env` sudah ada (lihat [README root](../README.md#mulai-cepat)). Dari folder `backend-java/`:

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

```powershell
java -cp "out;lib/*" id.ac.polinema.sortik.Main
```
