package id.ac.polinema.sortik.catalog.file;

import id.ac.polinema.sortik.auth.entity.User;

public final class BuktiTransfer extends StoredFile {
    private final long pemilikId;

    public BuktiTransfer(String nama, String mime, byte[] isi, long pemilikId) {
        super(nama, mime, isi);
        this.pemilikId = pemilikId;
    }

    public long getPemilikId() {
        return pemilikId;
    }

    @Override
    public String getJenis() {
        return "bukti";
    }

    @Override
    public boolean bolehDilihat(User user) {
        return user != null && (user.getId() == pemilikId || user.bolehLihatSemuaPesanan());
    }
}
