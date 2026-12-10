package id.ac.polinema.sortik.catalog.file;

import id.ac.polinema.sortik.auth.entity.User;

public final class FotoProduk extends StoredFile {
    public FotoProduk(String nama, String mime, byte[] isi) {
        super(nama, mime, isi);
    }

    @Override
    public String getJenis() {
        return "foto";
    }

    @Override
    public boolean bolehDilihat(User user) {
        return true;
    }
}
