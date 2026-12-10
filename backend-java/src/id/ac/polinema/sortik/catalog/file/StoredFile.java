package id.ac.polinema.sortik.catalog.file;

import id.ac.polinema.sortik.auth.entity.User;

public abstract class StoredFile {
    private final String nama;
    private final String mime;
    private final byte[] isi;

    protected StoredFile(String nama, String mime, byte[] isi) {
        this.nama = nama;
        this.mime = mime;
        this.isi = isi.clone();
    }

    public String getNama() {
        return nama;
    }

    public String getMime() {
        return mime;
    }

    public byte[] getIsi() {
        return isi.clone();
    }

    public abstract String getJenis();
    public abstract boolean bolehDilihat(User user);
}
