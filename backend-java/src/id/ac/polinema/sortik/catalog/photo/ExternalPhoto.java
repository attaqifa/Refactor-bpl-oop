package id.ac.polinema.sortik.catalog.photo;

import java.net.URI;

public final class ExternalPhoto implements PhotoSource {
    private final String url;

    public ExternalPhoto(String url) {
        if (url == null || url.length() > 488 || !isHttps(url)) {
            throw new IllegalArgumentException("Foto harus menggunakan tautan https:// yang valid.");
        }
        this.url = url;
    }

    private boolean isHttps(String value) {
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && !value.matches(".*\\s.*");
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public String url() {
        return url;
    }

    @Override
    public String nilaiSimpanan() {
        return url;
    }

    @Override
    public boolean bolehDihapus() {
        return false;
    }
}
