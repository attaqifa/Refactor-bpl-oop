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

    public void create(String nama) {
        validate(nama);
        String id = slug(nama);
        if (id.isEmpty()) {
            throw new AppException("Nama kategori harus berisi huruf atau angka.");
        }
        repository.create(new Category(id, nama.trim(), 0));
    }

    public void update(String id, String nama) {
        validate(nama);
        if (repository.findById(id).isEmpty()) {
            throw new AppException("Kategori tidak ditemukan.");
        }
        repository.update(new Category(id, nama.trim(), 0));
    }

    public void delete(String id) {
        repository.delete(id);
    }

    private void validate(String nama) {
        if (nama == null || nama.trim().isEmpty() || nama.trim().length() > 60) {
            throw new AppException("Nama kategori wajib diisi dan maksimal 60 karakter.");
        }
    }

    private String slug(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
