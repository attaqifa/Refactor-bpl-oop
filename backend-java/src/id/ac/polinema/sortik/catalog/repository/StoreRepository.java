package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.entity.Store;
import java.util.Optional;

public interface StoreRepository {
    Optional<Store> find();
    void update(Store store);
}
