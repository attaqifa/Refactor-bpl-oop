package id.ac.polinema.sortik.catalog.service;

import id.ac.polinema.sortik.catalog.entity.Category;
import id.ac.polinema.sortik.catalog.repository.CategoryRepository;
import id.ac.polinema.sortik.core.AppException;
import java.util.List;
import java.util.Locale;

public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> findAll() {
        return repository.findAll();
    }

    public void create(String nama, String lucide) {
        validate(nama, lucide);
        String id = slug(nama);
        if (id.isEmpty()) {
            throw new AppException("Nama kategori harus berisi huruf atau angka.");
        }
        repository.create(new Category(id, nama.trim(), icon(lucide), 0));
    }

    public void update(String id, String nama, String lucide) {
        validate(nama, lucide);
        if (repository.findById(id).isEmpty()) {
            throw new AppException("Kategori tidak ditemukan.");
        }
        repository.update(new Category(id, nama.trim(), icon(lucide), 0));
    }

    public void delete(String id) {
        if (repository.isUsedByProducts(id)) {
            throw new AppException("Kategori masih dipakai barang — pindahkan dulu barangnya ke kategori lain.");
        }
        repository.delete(id);
    }

    private void validate(String nama, String lucide) {
        if (nama == null || nama.trim().isEmpty() || nama.trim().length() > 60) {
            throw new AppException("Nama kategori wajib diisi dan maksimal 60 karakter.");
        }
        if (lucide != null && lucide.trim().length() > 40) {
            throw new AppException("Nama ikon terlalu panjang (maksimal 40 karakter).");
        }
    }

    private String icon(String value) {
        return value == null || value.trim().isEmpty() ? "tag" : value.trim();
    }

    private String slug(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
