package id.ac.polinema.sortik.catalog.service;

import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.catalog.file.BuktiTransfer;
import id.ac.polinema.sortik.catalog.file.FotoProduk;
import id.ac.polinema.sortik.catalog.file.StoredFile;
import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.photo.UploadedPhoto;
import id.ac.polinema.sortik.catalog.repository.FileStorage;
import id.ac.polinema.sortik.core.AppException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class FileService {
    private static final long MAX_UPLOAD_BYTES = 2L * 1024 * 1024;
    private final FileStorage storage;

    public FileService(FileStorage storage) {
        this.storage = storage;
    }

    public UploadedPhoto uploadPhoto(String sourcePath) {
        try {
            return uploadPhoto(Path.of(sourcePath));
        } catch (java.nio.file.InvalidPathException e) {
            throw new AppException("Lokasi berkas gambar tidak valid.", e);
        }
    }

    public UploadedPhoto uploadPhoto(Path source) {
        ImageData image = readImage(source);
        String name = UUID.randomUUID().toString() + "." + image.extension;
        UploadedPhoto photo = new UploadedPhoto(name);
        storage.save(new FotoProduk(name, image.mime, image.bytes));
        return photo;
    }

    public BuktiTransfer uploadProof(Path source, long ownerId) {
        ImageData image = readImage(source);
        String name = UUID.randomUUID().toString() + "." + image.extension;
        BuktiTransfer proof = new BuktiTransfer(name, image.mime, image.bytes, ownerId);
        storage.save(proof);
        return proof;
    }

    public Path downloadPhoto(String name, User user) {
        UploadedPhoto photo;
        try {
            photo = new UploadedPhoto(name);
        } catch (IllegalArgumentException e) {
            throw new AppException("Foto tidak ditemukan.", e);
        }
        FotoProduk file = storage.findFoto(photo.getNamaBerkas())
                .orElseThrow(() -> new AppException("Foto tidak ditemukan."));
        if (!file.bolehDilihat(user)) {
            throw new AppException("Anda tidak berhak melihat berkas ini.");
        }
        return writeToDownloadFolder(file);
    }

    public Path downloadProof(String name, User user) {
        BuktiTransfer file = storage.findBukti(name)
                .orElseThrow(() -> new AppException("Berkas tidak ditemukan."));
        if (!file.bolehDilihat(user)) {
            throw new AppException("Berkas tidak ditemukan.");
        }
        return writeToDownloadFolder(file);
    }

    private ImageData readImage(Path source) {
        try {
            long size = Files.size(source);
            if (size > MAX_UPLOAD_BYTES) {
                throw new AppException("Ukuran gambar maksimal 2 MB.");
            }
            byte[] bytes = Files.readAllBytes(source);
            if (bytes.length > MAX_UPLOAD_BYTES) {
                throw new AppException("Ukuran gambar maksimal 2 MB.");
            }
            if (bytes.length == 0) {
                throw new AppException("Berkas gambar kosong.");
            }
            if (isJpeg(bytes)) {
                return new ImageData(bytes, "image/jpeg", "jpg");
            }
            if (isPng(bytes)) {
                return new ImageData(bytes, "image/png", "png");
            }
            if (isWebp(bytes)) {
                return new ImageData(bytes, "image/webp", "webp");
            }
            throw new AppException("Hanya gambar JPG, PNG, atau WebP.");
        } catch (IOException e) {
            throw new AppException("Berkas gambar tidak bisa dibaca.", e);
        }
    }

    private boolean isJpeg(byte[] bytes) {
        return bytes.length >= 3 && (bytes[0] & 0xff) == 0xff
                && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
    }

    private boolean isPng(byte[] bytes) {
        byte[] signature = {(byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a};
        if (bytes.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (bytes[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private boolean isWebp(byte[] bytes) {
        return bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I'
                && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E'
                && bytes[10] == 'B' && bytes[11] == 'P';
    }

    private Path writeToDownloadFolder(StoredFile file) {
        try {
            Path folder = Path.of("unduhan").toAbsolutePath().normalize();
            Files.createDirectories(folder);
            Path destination = folder.resolve(file.getNama()).normalize();
            if (!destination.getParent().equals(folder)) {
                throw new AppException("Nama berkas unduhan tidak valid.");
            }
            Files.write(destination, file.getIsi());
            return destination;
        } catch (IOException e) {
            throw new AppException("Berkas tidak bisa disimpan ke folder unduhan.", e);
        }
    }

    private static final class ImageData {
        private final byte[] bytes;
        private final String mime;
        private final String extension;

        private ImageData(byte[] bytes, String mime, String extension) {
            this.bytes = bytes;
            this.mime = mime;
            this.extension = extension;
        }
    }
}
