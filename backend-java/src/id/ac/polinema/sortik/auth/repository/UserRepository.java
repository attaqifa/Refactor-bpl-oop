package id.ac.polinema.sortik.auth.repository;

import id.ac.polinema.sortik.auth.entity.User;
import java.time.Instant;
import java.util.Optional;

public interface UserRepository {
    Optional<User> cariEmail(String email);
    Optional<String> ambilHash(String email);
    Optional<String> ambilStatus(String email);
    
    User simpanPembeli(String nama, String email, String hashKataSandi);
    
    boolean terkunci(String kunciLogin);
    int catatGagal(String kunciLogin);
    void hapusGagal(String kunciLogin);
    void simpanToken(String email, String hashToken, Instant waktuKedaluwarsa);
    Optional<Long> cariIdToken(String hashToken);
    void ubahSandi(long idPengguna, String hashKataSandi);
}
