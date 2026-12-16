package id.ac.polinema.sortik.auth.service;

import id.ac.polinema.sortik.auth.mail.MailSender;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

public class PasswordResetService {
    private final UserRepository repositori;
    private final MailSender pengirimPesan;
    private final PasswordHasher pengolahHashSandi;
    private final SecureRandom angkaAcak = new SecureRandom();

    public PasswordResetService(UserRepository repositori, MailSender pengirimPesan, PasswordHasher pengolahHashSandi) {
        this.repositori = repositori;
        this.pengirimPesan = pengirimPesan;
        this.pengolahHashSandi = pengolahHashSandi;
    }

    public void buatToken(String email) {
        byte[] dataAcak = new byte[32];
        angkaAcak.nextBytes(dataAcak);
        String tokenReset = HexFormat.of().formatHex(dataAcak);
        String emailBersih = email == null ? "" : email.trim().toLowerCase();
        repositori.simpanToken(emailBersih, hashToken(tokenReset), Instant.now().plusSeconds(1800));
        pengirimPesan.kirim(emailBersih, "Reset kata sandi SORTIK", "Token reset (berlaku 30 menit): " + tokenReset);
    }

    public void gantiSandi(String tokenReset, String kataSandiBaru) {
        if (kataSandiBaru == null || kataSandiBaru.length() < 8) {
            throw new IllegalArgumentException("Kata sandi minimal 8 karakter.");
        }
        String hashToken = hashToken(tokenReset == null ? "" : tokenReset.trim());
        long idPengguna = repositori.cariIdToken(hashToken)
                .orElseThrow(() -> new IllegalArgumentException("Token tidak valid atau sudah kedaluwarsa."));
        repositori.ubahSandi(idPengguna, pengolahHashSandi.buatHash(kataSandiBaru));
    }

    private String hashToken(String nilai) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(nilai.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Tidak dapat membuat hash token.", e);
        }
    }
}
