
package id.ac.polinema.sortik.auth.service;

import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.repository.UserRepository;

import java.util.Locale;
import java.util.Optional;

// class ini mengatur proses login dan pendaftaran pengguna
public class AuthService {

    // batas salah login sebelum akun dikunci sementara
    private static final int MAX_ATTEMPTS = 5;

    private final UserRepository repository;
    private final PasswordHasher hasher;

    // repository dan hasher diterima dari luar supaya gampang diganti saat pengujian
    public AuthService(UserRepository repository, PasswordHasher hasher){
        this.repository = repository;
        this.hasher = hasher;
    }

    // pendaftaran dari aplikasi hanya dibuka untuk pembeli
    // pendaftaran dari aplikasi selalu membuat akun pembeli
    public User registerPembeli(String nama, String email, String password) {
        String cleanName = nama == null ? "" : nama.trim();
        String cleanEmail = normalizeEmail(email);

        validateRegistration(cleanName, cleanEmail, password);

        return repository.registerPembeli(cleanName, cleanEmail, hasher.hash(password));
    }

    // memeriksa email, password, status akun, dan batas login gagal
    public User login(String email, String password) {
        String cleanEmail = normalizeEmail(email);
        String lockKey = cleanEmail;

        if (repository.isLocked(lockKey)) {
            throw new IllegalArgumentException("Terlalu banyak percobaan. Coba lagi setelah 60 detik.");
        }

        Optional<String> storedHash = repository.findPasswordHash(cleanEmail);
        boolean valid = storedHash.isPresent() && hasher.verify(password, storedHash.get());

        if (!valid) {
            int attempts = repository.recordFailedLogin(lockKey);

            if (attempts >= MAX_ATTEMPTS) {
                throw new IllegalArgumentException("Login gagal 5 kali. Akun dikunci selama 60 detik.");
            }

            throw new IllegalArgumentException("Email atau kata sandi salah. Percobaan " + attempts + "/5.");
        }

        User user = repository.findByEmail(cleanEmail)
            .orElseThrow(() -> new IllegalArgumentException("Akun tidak ditemukan."));

        String status = repository.findStatus(cleanEmail).orElse("nonaktif");

        if (!"aktif".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("Akun sedang nonaktif.");
        }
        repository.clearFailedLogin(lockKey);

        return user;
    }

    // mengecek data sebelum akun baru disimpan
    private void validateRegistration(String nama, String email, String password){
        if (nama.isBlank()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }

        if (email.isBlank()
                || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Kata sandi minimal 8 karakter."
            );
        }
    }

    // merapikan email supaya pencarian tidak terganggu spasi atau huruf besar
    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
