package id.ac.polinema.sortik.auth.repository;

import id.ac.polinema.sortik.auth.entity.User;
import java.time.Instant;
import java.util.Optional;

// interface ini berisi aturan akses data pengguna
public interface UserRepository {
    // mencari akun berdasarkan email
    Optional<User> cariEmail(String email);
    Optional<String> ambilHash(String email);
    Optional<String> ambilStatus(String email);
    // membuat akun baru dengan role pembeli
    User simpanPembeli(String nama, String email, String hashKataSandi);
    // mengecek apakah login sedang dikunci
    boolean terkunci(String kunciLogin);
    int catatGagal(String kunciLogin);
    void hapusGagal(String kunciLogin);
    void simpanToken(String email, String hashToken, Instant waktuKedaluwarsa);
    Optional<Long> cariIdToken(String hashToken);
    void ubahSandi(long idPengguna, String hashKataSandi);
}
