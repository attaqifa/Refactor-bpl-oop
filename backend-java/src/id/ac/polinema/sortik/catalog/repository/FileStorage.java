package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.file.BuktiTransfer;
import id.ac.polinema.sortik.catalog.file.FotoProduk;
import id.ac.polinema.sortik.catalog.file.StoredFile;
import java.util.Optional;

public interface FileStorage {
    void save(StoredFile file);
    Optional<FotoProduk> findFoto(String nama);
    Optional<BuktiTransfer> findBukti(String nama);
    boolean existsFoto(String nama);
    void deleteIfUnreferenced(String nama);
}
