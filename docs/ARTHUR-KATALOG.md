# Modul Katalog — Arthur

> **Catatan:** upload foto, `FileService`/`StoredFile`/`BuktiTransfer`, serta menu toko dan rekening sudah dipangkas.
> Bagian di bawah yang menyebutnya sudah tidak berlaku. Daftar lengkap: [Fitur yang Dibuang](02-PEMBAGIAN-TUGAS.md#fitur-yang-dibuang).

## Cakupan

Modul Java terminal ini menangani produk, kategori, foto utama produk, serta informasi
toko, ongkir, dan rekening. Kolom `rak_kode` ditampilkan tanpa fitur edit. Produk dibatasi
satu foto sesuai pembagian tugas. Tabel database tidak diubah.

## Diagram class

```mermaid
classDiagram
    ProductMenu --> ProductService
    ProductMenu --> CategoryService
    ProductMenu --> FileService
    CategoryMenu --> CategoryService
    StoreMenu --> StoreService
    StoreMenu --> FileService
    ProductService --> ProductRepository
    ProductService --> FileStorage
    CategoryService --> CategoryRepository
    StoreService --> StoreRepository
    StoreService --> FileStorage
    ProductRepository <|.. JdbcProductRepository
    CategoryRepository <|.. JdbcCategoryRepository
    StoreRepository <|.. JdbcStoreRepository
    FileStorage <|.. JdbcFileStorage
    Product "1" --> "0..1" PhotoSource
    PhotoSource <|.. UploadedPhoto
    PhotoSource <|.. ExternalPhoto
    StoredFile <|-- FotoProduk
    StoredFile <|-- BuktiTransfer
    ProductMenu --> Session
    CategoryMenu --> Session
    StoreMenu --> Session
```

`Menu` hanya menangani input/output. Service memvalidasi aturan bisnis dan bergantung pada
interface repository/storage; implementasi JDBC menjadi satu-satunya tempat SQL. Entity
`Product`, `Category`, dan `Store` hanya membawa data; harga setelah diskon dihitung oleh
`Product.hargaJual()`.

## Keputusan OOP

- **DIP:** `ProductService(ProductRepository, FileStorage)` dan `StoreService(StoreRepository, FileStorage)`
  dapat menggunakan implementasi storage lain tanpa mengubah aturan layanan.
- **Polimorfisme/OCP:** `PhotoSource.url()` dan `bolehDihapus()` membedakan tautan luar
  (`ExternalPhoto`) dengan foto unggahan (`UploadedPhoto`) tanpa percabangan berdasarkan isi URL.
  `StoredFile` memiliki dua turunan: foto produk dapat dilihat semua pengguna, sedangkan bukti
  transfer hanya pemilik/staff/admin yang boleh melihat.
- **Stok aman:** edit produk mengunci baris dengan `FOR UPDATE`, lalu menerapkan selisih terhadap
  stok lama dalam transaksi. Foto lama hanya dihapus dari BYTEA jika tidak lagi dipakai produk,
  toko, atau pengguna lain.
- **Keutuhan data:** penghapusan produk ditolak jika sudah tercatat pada riwayat pesanan;
  kategori yang masih dipakai juga tidak dapat dihapus. Pembaruan toko dan rekening disimpan
  dalam satu transaksi.

## Validasi

Kompilasi seluruh modul dari `backend-java/`:

```powershell
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Skenario manual yang perlu dijalankan dengan database seed: tambah/edit/hapus produk,
pastikan perubahan stok tidak menimpa checkout, gunakan foto HTTPS dan unggahan, unduh foto,
tambah/edit/hapus kategori (termasuk kategori yang masih dipakai), lalu ubah ongkir dan
rekening sebagai admin.
