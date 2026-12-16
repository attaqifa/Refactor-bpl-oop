package id.ac.polinema.sortik.auth.service;

// interface ini jadi aturan untuk proses hashing kata sandi
public interface PasswordHasher {
    // membuat hash dari kata sandi sebelum disimpan
    String buatHash(String kataSandi);
    // mengecek kata sandi input dengan hash dari database
    boolean cekHash(String kataSandi, String hashTersimpan);
}
