package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.entity.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findById(long id);
    Product create(Product product);
    Product update(Product product, Integer stokSaatFormDibuka);
    void delete(long id);
}
