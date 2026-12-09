package id.ac.polinema.sortik.auth.service;

import id.ac.polinema.sortik.auth.mail.MailSender;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

public class PasswordResetService {
    private final UserRepository repository;
    private final MailSender mailer;
    private final PasswordHasher hasher;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(UserRepository repository, MailSender mailer, PasswordHasher hasher) {
        this.repository = repository;
        this.mailer = mailer;
        this.hasher = hasher;
    }

    public void requestReset(String email) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        repository.saveResetToken(normalizedEmail, sha256(token), Instant.now().plusSeconds(1800));
        mailer.send(normalizedEmail, "Reset kata sandi SORTIK", "Token reset (berlaku 30 menit): " + token);
    }

    public void resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Kata sandi minimal 8 karakter.");
        }
        String tokenHash = sha256(token == null ? "" : token.trim());
        long userId = repository.findIdByValidResetToken(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token tidak valid atau sudah kedaluwarsa."));
        repository.updatePassword(userId, hasher.hash(newPassword));
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Tidak dapat membuat hash token.", e);
        }
    }
}
