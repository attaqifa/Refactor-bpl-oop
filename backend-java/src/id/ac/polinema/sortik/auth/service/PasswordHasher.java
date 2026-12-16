package id.ac.polinema.sortik.auth.service;

public interface PasswordHasher {
    String buatHash(String kataSandi);
    boolean cekHash(String kataSandi, String hashTersimpan);
}
