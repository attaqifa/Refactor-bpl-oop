package id.ac.polinema.sortik.auth.service;

public interface PasswordHasher {
    String hash(String password);
    boolean verify(String password, String encodedHash);
}
