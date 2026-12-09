package id.ac.polinema.sortik.auth.repository;

import id.ac.polinema.sortik.auth.entity.User;
import java.time.Instant;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByEmail(String email);
    Optional<String> findPasswordHash(String email);
    Optional<String> findStatus(String email);
    User registerPembeli(String nama, String email, String passwordHash);
    boolean isLocked(String key);
    int recordFailedLogin(String key);
    void clearFailedLogin(String key);
    void saveResetToken(String email, String tokenHash, Instant expiresAt);
    Optional<Long> findIdByValidResetToken(String tokenHash);
    void updatePassword(long userId, String passwordHash);
}
