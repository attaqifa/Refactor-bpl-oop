package id.ac.polinema.sortik.catalog.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.catalog.entity.Category;
import id.ac.polinema.sortik.catalog.entity.Product;
import id.ac.polinema.sortik.catalog.photo.ExternalPhoto;
import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.service.CategoryService;
import id.ac.polinema.sortik.catalog.service.FileService;
import id.ac.polinema.sortik.catalog.service.ProductService;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductMenu implements Menu {
    private final ConsoleIO io;
    private final ProductService products;
    private final CategoryService categories;
    private final FileService files;
    private final Session session;

    public ProductMenu(ConsoleIO io, ProductService products, CategoryService categories,
                       FileService files, Session session) {
        this.io = io;
        this.products = products;
        this.categories = categories;
        this.files = files;
        this.session = session;
    }

    @Override
    public String title() {
        return "Katalog produk";
    }

    @Override
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== KATALOG PRODUK ===");
            System.out.println("1. Lihat produk");
            System.out.println("2. Unduh foto produk");
            if (canManageCatalog()) {
                System.out.println("3. Tambah produk");
                System.out.println("4. Edit produk");
                System.out.println("5. Hapus produk");
            }
            System.out.println("0. Kembali");
            int choice = io.readInt("Pilih: ");
            try {
                switch (choice) {
                    case 1:
                        listProducts();
                        break;
                    case 2:
                        downloadPhoto();
                        break;
                    case 3:
                        requireCatalogAccess();
                        createProduct();
                        break;
                    case 4:
                        requireCatalogAccess();
                        editProduct();
                        break;
                    case 5:
                        requireCatalogAccess();
                        deleteProduct();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Pilihan tidak tersedia.");
                }
            } catch (AppException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }

    private void listProducts() {
        List<Product> rows = products.findAll();
        Map<String, String> categoryNames = new HashMap<>();
        for (Category category : categories.findAll()) {
            categoryNames.put(category.getId(), category.getNama());
        }
        if (rows.isEmpty()) {
            System.out.println("Belum ada produk.");
            return;
        }
        for (Product product : rows) {
            String photo = product.getFoto() == null ? "-" : product.getFoto().url();
            System.out.printf("#%d | %s | kategori: %s | harga: %d | harga jual: %d "
                            + "| diskon: %d%% | stok: %d | terjual: %d | rak: %s | foto: %s%n",
                    product.getId(), product.getNama(),
                    categoryNames.getOrDefault(product.getKategoriId(), product.getKategoriId()),
                    product.getHarga(), product.hargaJual(), product.getDiskon(), product.getStok(),
                    product.getTerjual(), product.getRakKode() == null ? "-" : product.getRakKode(), photo);
            System.out.println("  " + product.getDeskripsi());
        }
    }

    private void createProduct() {
        System.out.println("Kategori yang tersedia:");
        printCategories();
        String nama = io.readLine("Nama barang: ");
        String kategori = io.readLine("ID kategori: ");
        int harga = io.readInt("Harga: ");
        int diskon = io.readInt("Diskon (0–100): ");
        int stok = io.readInt("Stok: ");
        String deskripsi = io.readLine("Deskripsi: ");
        PhotoSource photo = readPhoto();
        Product created = products.create(nama, kategori, harga, diskon, stok, deskripsi, photo);
        System.out.println("Produk #" + created.getId() + " berhasil ditambahkan.");
    }

    private void editProduct() {
        Product old = products.findById(readId());
        System.out.println("Kategori yang tersedia:");
        printCategories();
        String nama = io.readLine("Nama [" + old.getNama() + "]: ");
        String kategori = io.readLine("ID kategori [" + old.getKategoriId() + "]: ");
        int harga = readOptionalInt("Harga [" + old.getHarga() + "]: ", old.getHarga());
        int diskon = readOptionalInt("Diskon [" + old.getDiskon() + "]: ", old.getDiskon());
        int stok = readOptionalInt("Stok [" + old.getStok() + "]: ", old.getStok());
        String deskripsi = io.readLine("Deskripsi [" + old.getDeskripsi() + "]: ");
        String photoInput = io.readLine("Foto baru (kosongkan untuk tetap, '-' untuk hapus): ");
        PhotoSource photo = old.getFoto();
        if (photoInput.equals("-")) {
            photo = null;
        } else if (!photoInput.isEmpty()) {
            photo = readPhoto();
        }
        products.update(old.getId(), blankAs(nama, old.getNama()), blankAs(kategori, old.getKategoriId()),
                harga, diskon, stok, blankAs(deskripsi, old.getDeskripsi()), photo, old.getStok());
        System.out.println("Produk berhasil diperbarui.");
    }

    private void deleteProduct() {
        long id = readId();
        Product product = products.findById(id);
        if (io.confirm("Hapus " + product.getNama() + "?")) {
            products.delete(id);
            System.out.println("Produk berhasil dihapus.");
        }
    }

    private void downloadPhoto() {
        Product product = products.findById(readId());
        PhotoSource photo = product.getFoto();
        if (photo == null) {
            throw new AppException("Produk ini belum memiliki foto.");
        }
        if (!photo.bolehDihapus()) {
            throw new AppException("Foto produk ini menggunakan tautan luar, bukan berkas di database.");
        }
        Path saved = files.downloadPhoto(photo.nilaiSimpanan(), session.getUser());
        System.out.println("Foto disimpan ke " + saved.toAbsolutePath());
    }

    private void printCategories() {
        for (Category category : categories.findAll()) {
            System.out.println(category.getId() + " — " + category.getNama());
        }
    }

    private PhotoSource readPhoto() {
        System.out.println("Sumber foto: 1. Tautan HTTPS  2. Unggah berkas  0. Tanpa foto");
        int choice = io.readInt("Pilih sumber: ");
        if (choice == 1) {
            try {
                return new ExternalPhoto(io.readLine("Tautan HTTPS: "));
            } catch (IllegalArgumentException e) {
                throw new AppException(e.getMessage());
            }
        }
        if (choice == 2) {
            return files.uploadPhoto(io.readLine("Path berkas JPG/PNG/WebP: "));
        }
        if (choice == 0) {
            return null;
        }
        throw new AppException("Pilihan sumber foto tidak tersedia.");
    }

    private boolean canManageCatalog() {
        return session.getUser() != null && session.getUser().bolehLihatSemuaPesanan();
    }

    private void requireCatalogAccess() {
        if (!canManageCatalog()) {
            throw new AppException("Hanya staff/admin yang dapat mengelola produk.");
        }
    }

    private long readId() {
        try {
            return Long.parseLong(io.readLine("ID produk: "));
        } catch (NumberFormatException e) {
            throw new AppException("ID produk harus berupa angka.");
        }
    }

    private int readOptionalInt(String prompt, int currentValue) {
        String value = io.readLine(prompt);
        if (value.isEmpty()) {
            return currentValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new AppException("Masukkan bilangan bulat yang valid.");
        }
    }

    private String blankAs(String value, String fallback) {
        return value.isEmpty() ? fallback : value;
    }
}
