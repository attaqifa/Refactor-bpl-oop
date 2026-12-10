package id.ac.polinema.sortik.catalog.service;

import id.ac.polinema.sortik.catalog.entity.BankAccount;
import id.ac.polinema.sortik.catalog.entity.Store;
import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.repository.FileStorage;
import id.ac.polinema.sortik.catalog.repository.StoreRepository;
import id.ac.polinema.sortik.core.AppException;
import java.util.List;

public class StoreService {
    private final StoreRepository repository;
    private final FileStorage storage;

    public StoreService(StoreRepository repository, FileStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    public Store find() {
        return repository.find().orElseThrow(() -> new AppException("Data toko belum diisi."));
    }

    public void update(String nama, String alamat, String jam, String wa, int ongkir,
                       PhotoSource logo, PhotoSource qris, List<BankAccount> rekening) {
        Store old;
        try {
            validate(nama, alamat, jam, wa, ongkir, rekening);
            old = find();
            validateStoredPhoto(logo);
            validateStoredPhoto(qris);
            Store updated = new Store(old.getId(), nama.trim(), alamat.trim(), jam.trim(),
                    wa == null ? "" : wa.replaceAll("\\D", ""), ongkir, logo, qris, rekening);
            repository.update(updated);
        } catch (RuntimeException e) {
            try {
                cleanupNewPhoto(logo);
                cleanupNewPhoto(qris);
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
        cleanupOldPhoto(old.getLogo(), logo);
        cleanupOldPhoto(old.getQris(), qris);
    }

    private void validate(String nama, String alamat, String jam, String wa, int ongkir,
                          List<BankAccount> rekening) {
        if (nama == null || nama.trim().isEmpty() || nama.trim().length() > 100) {
            throw new AppException("Nama toko wajib diisi dan maksimal 100 karakter.");
        }
        if (alamat == null || alamat.length() > 300) {
            throw new AppException("Alamat terlalu panjang (maksimal 300 karakter).");
        }
        if (jam == null || jam.length() > 100) {
            throw new AppException("Jam buka terlalu panjang (maksimal 100 karakter).");
        }
        if (ongkir < 0 || ongkir > 10_000_000) {
            throw new AppException("Ongkir harus bilangan bulat 0–10000000.");
        }
        if (rekening == null || rekening.size() > 10) {
            throw new AppException("Rekening maksimal 10.");
        }
        for (BankAccount account : rekening) {
            if (account.getBank() == null || account.getBank().trim().isEmpty()
                    || account.getBank().trim().length() > 60
                    || account.getNomor() == null || account.getNomor().length() > 40
                    || account.getAtasNama() == null || account.getAtasNama().length() > 100) {
                throw new AppException("Data rekening tidak valid.");
            }
        }
    }

    private void validateStoredPhoto(PhotoSource photo) {
        if (photo != null && photo.bolehDihapus()
                && !storage.existsFoto(photo.nilaiSimpanan())) {
            throw new AppException("Foto unggahan tidak ditemukan.");
        }
        if (photo != null && !photo.bolehDihapus() && photo.nilaiSimpanan().length() > 488) {
            throw new AppException("Tautan foto terlalu panjang.");
        }
    }

    private void cleanupOldPhoto(PhotoSource oldPhoto, PhotoSource newPhoto) {
        if (oldPhoto != null && oldPhoto.bolehDihapus() && (newPhoto == null
                || !oldPhoto.nilaiSimpanan().equals(newPhoto.nilaiSimpanan()))) {
            storage.deleteIfUnreferenced(oldPhoto.nilaiSimpanan());
        }
    }

    private void cleanupNewPhoto(PhotoSource photo) {
        if (photo != null && photo.bolehDihapus()) {
            storage.deleteIfUnreferenced(photo.nilaiSimpanan());
        }
    }
}
