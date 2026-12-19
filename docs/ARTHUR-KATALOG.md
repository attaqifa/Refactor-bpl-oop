# Modul Katalog (Averose Arthur)

## Cakupan

Modul ini menangani produk dan kategori. Semua pengguna yang sudah login bisa melihat produk dan kategori. Hanya staff dan admin yang bisa menambah, mengedit, dan menghapus. Tabel database tidak diubah.

- Produk menyimpan satu foto utama berupa tautan `https://` (tabel `produk_foto`). Tidak ada upload berkas.
- Kolom `rak_kode` hanya ditampilkan, tidak bisa diedit.
- Harga setelah diskon dihitung di `Product.hargaJual()`.

## Diagram class

```mermaid
classDiagram
    ProductMenu --> ProductService
    ProductMenu --> CategoryService
    ProductMenu --> Session
    CategoryMenu --> CategoryService
    CategoryMenu --> Session
    ProductService --> ProductRepository
    CategoryService --> CategoryRepository
    ProductRepository <|.. JdbcProductRepository
    CategoryRepository <|.. JdbcCategoryRepository
    JdbcProductRepository ..> Product
    JdbcCategoryRepository ..> Category
```

Menu hanya menangani input dan output. Service memvalidasi data (nama wajib, harga dan diskon dalam batas, stok tidak negatif) dan hanya mengenal interface repository. Implementasi JDBC menjadi satu-satunya tempat SQL. `ProductRepository` juga dipakai `CartService` dan `OrderService` di modul Transaksi.

## Aturan data

- Produk yang sudah tercatat di riwayat pesanan tidak bisa dihapus. Pengguna diminta mengosongkan stoknya.
- Kategori yang masih dipakai produk tidak bisa dihapus.
- ID kategori dibuat dari nama kategori (huruf kecil, spasi jadi tanda hubung).

## Uji manual

Dengan database seed, login sebagai `staff@sortik.id`, lalu:

1. Tambah produk dengan foto tautan HTTPS, edit, lalu hapus.
2. Coba hapus produk yang sudah ada di pesanan (harus ditolak).
3. Tambah, ubah, dan hapus kategori. Coba hapus kategori yang masih dipakai (harus ditolak).
