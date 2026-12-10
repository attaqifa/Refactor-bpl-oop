package id.ac.polinema.sortik.catalog.service;

import id.ac.polinema.sortik.catalog.entity.Product;
import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.repository.FileStorage;
import id.ac.polinema.sortik.catalog.repository.ProductRepository;
import id.ac.polinema.sortik.core.AppException;
import java.util.List;

public class ProductService {
    private final ProductRepository repository;
    private final FileStorage storage;

    public ProductService(ProductRepository repository, FileStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AppException("Barang tidak ditemukan."));
    }

    public Product create(String nama, String kategoriId, int harga, int diskon, int stok,
                          String deskripsi, PhotoSource foto) {
        try {
            validate(nama, kategoriId, harga, diskon, stok, deskripsi, foto);
            return repository.create(new Product(0, nama.trim(), kategoriId.trim(), harga,
                    diskon, stok, null, deskripsi.trim(), foto, 0));
        } catch (RuntimeException e) {
            try {
                cleanupNewPhoto(foto);
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }

    public Product update(long id, String nama, String kategoriId, int harga, int diskon, int stok,
                          String deskripsi, PhotoSource foto, Integer stokSaatFormDibuka) {
        Product old;
        Product saved;
        try {
            validate(nama, kategoriId, harga, diskon, stok, deskripsi, foto);
            old = findById(id);
            Product updated = new Product(id, nama.trim(), kategoriId.trim(), harga, diskon, stok,
                    old.getRakKode(), deskripsi.trim(), foto, old.getTerjual());
            saved = repository.update(updated, stokSaatFormDibuka);
        } catch (RuntimeException e) {
            try {
                cleanupNewPhoto(foto);
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
        if (old.getFoto() != null && old.getFoto().bolehDihapus()
                && (foto == null || !old.getFoto().nilaiSimpanan().equals(foto.nilaiSimpanan()))) {
            storage.deleteIfUnreferenced(old.getFoto().nilaiSimpanan());
        }
        return saved;
    }

    public void delete(long id) {
        Product old = findById(id);
        repository.delete(id);
        if (old.getFoto() != null && old.getFoto().bolehDihapus()) {
            storage.deleteIfUnreferenced(old.getFoto().nilaiSimpanan());
        }
    }

    private void validate(String nama, String kategoriId, int harga, int diskon, int stok,
                          String deskripsi, PhotoSource foto) {
        if (nama == null || nama.trim().isEmpty() || nama.trim().length() > 150) {
            throw new AppException("Nama barang wajib diisi dan maksimal 150 karakter.");
        }
        if (kategoriId == null || kategoriId.trim().isEmpty()) {
            throw new AppException("Pilih kategori yang valid.");
        }
        if (harga < 0 || harga > 2_000_000_000) {
            throw new AppException("Harga harus bilangan bulat 0–2000000000.");
        }
        if (diskon < 0 || diskon > 100) {
            throw new AppException("Diskon harus bilangan bulat 0–100.");
        }
        if (stok < 0 || stok > 1_000_000) {
            throw new AppException("Stok harus bilangan bulat 0–1000000.");
        }
        if (deskripsi == null || deskripsi.length() > 4000) {
            throw new AppException("Deskripsi terlalu panjang (maksimal 4000 karakter).");
        }
        if (foto != null && foto.bolehDihapus()
                && !storage.existsFoto(foto.nilaiSimpanan())) {
            throw new AppException("Foto unggahan tidak ditemukan.");
        }
        if (foto != null && !foto.bolehDihapus()
                && foto.nilaiSimpanan().length() > 488) {
            throw new AppException("Tautan foto terlalu panjang.");
        }
    }

    private void cleanupNewPhoto(PhotoSource photo) {
        if (photo != null && photo.bolehDihapus()) {
            storage.deleteIfUnreferenced(photo.nilaiSimpanan());
        }
    }
}
