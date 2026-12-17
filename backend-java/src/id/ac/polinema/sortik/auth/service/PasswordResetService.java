package id.ac.polinema.sortik.auth.service;

import id.ac.polinema.sortik.auth.repository.UserRepository;
import java.util.Locale;

public class PasswordResetService {
    private final UserRepository repositori;
    private final PasswordHasher pengolahHashSandi;

    public PasswordResetService(UserRepository repositori, PasswordHasher pengolahHashSandi) {
        this.repositori = repositori;
        this.pengolahHashSandi = pengolahHashSandi;
    }

    public void gantiSandi(String email, String kataSandiBaru) {
        String emailBersih = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        if (emailBersih.isBlank()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }
        if (kataSandiBaru == null || kataSandiBaru.length() < 8) {
            throw new IllegalArgumentException(
                    "Kata sandi minimal 8 karakter.");
        }

        String hashSandi = pengolahHashSandi.buatHash(kataSandiBaru);
        boolean berhasil = repositori.ubahSandi(emailBersih, hashSandi);
        if (!berhasil) {
            throw new IllegalArgumentException("Email tidak ditemukan.");
        }
    }
}
