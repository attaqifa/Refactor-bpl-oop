package id.ac.polinema.sortik.catalog.photo;

public final class PhotoSourceFactory {
    private PhotoSourceFactory() {
    }

    public static PhotoSource fromStoredValue(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        if (value.regionMatches(true, 0, "https://", 0, 8)) {
            return new ExternalPhoto(value);
        }
        return new UploadedPhoto(value);
    }
}
