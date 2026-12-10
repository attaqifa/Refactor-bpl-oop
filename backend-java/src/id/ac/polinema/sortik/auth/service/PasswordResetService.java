package id.ac.polinema.sortik.auth.service;

import id.ac.polinema.sortik.auth.mail.MailSender;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

// class ini mengatur permintaan token dan penggantian kata sandi
public class PasswordResetService {
    private final UserRepository repository;
    private final MailSender mailer;
    private final PasswordHasher hasher;
    private final SecureRandom random = new SecureRandom();

    // repository, pengirim pesan, dan hasher bisa diganti tanpa mengubah class ini
    public PasswordResetService(UserRepository repository, MailSender mailer, PasswordHasher hasher) {
        this.repository = repository;
        this.mailer = mailer;
        this.hasher = hasher;
    }

    // membuat token acak, menyimpan hash-nya, lalu mengirim token ke pengguna
    public void requestReset(String email) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        repository.saveResetToken(normalizedEmail, sha256(token), Instant.now().plusSeconds(1800));
        mailer.send(normalizedEmail, "Reset kata sandi SORTIK", "Token reset (berlaku 30 menit): " + token);
    }

    // mengecek token lalu mengganti kata sandi jika token masih berlaku
    public void resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Kata sandi minimal 8 karakter.");
        }
        String tokenHash = sha256(token == null ? "" : token.trim());
        long userId = repository.findIdByValidResetToken(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token tidak valid atau sudah kedaluwarsa."));
        repository.updatePassword(userId, hasher.hash(newPassword));
    }

    // mengubah token menjadi hash sha256 sebelum disimpan atau dicari
    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Tidak dapat membuat hash token.", e);
        }
    }
}
