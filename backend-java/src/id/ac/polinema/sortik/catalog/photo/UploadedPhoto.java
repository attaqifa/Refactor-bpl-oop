package id.ac.polinema.sortik.catalog.photo;

import java.util.regex.Pattern;

public final class UploadedPhoto implements PhotoSource {
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]{1,64}\\.(jpg|png|webp)");
    private final String namaBerkas;

    public UploadedPhoto(String namaBerkas) {
        if (namaBerkas == null || !VALID_NAME.matcher(namaBerkas).matches()) {
            throw new IllegalArgumentException("Nama berkas foto tidak valid.");
        }
        this.namaBerkas = namaBerkas;
    }

    public String getNamaBerkas() {
        return namaBerkas;
    }

    @Override
    public String url() {
        return "/api/berkas/foto/" + namaBerkas;
    }

    @Override
    public String nilaiSimpanan() {
        return namaBerkas;
    }

    @Override
    public boolean bolehDihapus() {
        return true;
    }
}
