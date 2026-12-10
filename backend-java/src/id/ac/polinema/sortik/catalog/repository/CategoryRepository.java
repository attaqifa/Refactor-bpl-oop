package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.entity.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    List<Category> findAll();
    Optional<Category> findById(String id);
    boolean isUsedByProducts(String id);
    void create(Category category);
    void update(Category category);
    void delete(String id);
}
