package id.ac.polinema.sortik.auth.repository;

import id.ac.polinema.sortik.auth.entity.User;
import java.time.Instant;
import java.util.Optional;

// interface ini berisi aturan akses data pengguna
public interface UserRepository {
    // mencari akun berdasarkan email
    Optional<User> findByEmail(String email);
    Optional<String> findPasswordHash(String email);
    Optional<String> findStatus(String email);
    // membuat akun baru dengan role pembeli
    User registerPembeli(String nama, String email, String passwordHash);
    // mengecek apakah login sedang dikunci
    boolean isLocked(String key);
    int recordFailedLogin(String key);
    void clearFailedLogin(String key);
    void saveResetToken(String email, String tokenHash, Instant expiresAt);
    Optional<Long> findIdByValidResetToken(String tokenHash);
    void updatePassword(long userId, String passwordHash);
}
