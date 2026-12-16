package id.ac.polinema.sortik.auth.menu;

import id.ac.polinema.sortik.auth.service.PasswordResetService;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;

public class ResetPasswordMenu implements Menu {
    private final ConsoleIO masukan;
    private final PasswordResetService layananReset;

    public ResetPasswordMenu(ConsoleIO masukan, PasswordResetService layananReset) {
        this.masukan = masukan;
        this.layananReset = layananReset;
    }

    @Override
    public String title() {
        return "Lupa kata sandi";
    }

    @Override
    public void run() {
        String email = masukan.readLine("Email akun: ");
        layananReset.buatToken(email);

        System.out.println("Jika email terdaftar, token reset telah dibuat.");

        if (masukan.confirm("Apakah ingin langsung memasukkan token sekarang?")) {
            String token = masukan.readLine("Token reset: ");
            String kataSandi = masukan.readLine("Kata sandi baru (min. 8 karakter): ");

            layananReset.gantiSandi(token, kataSandi);
            System.out.println("Kata sandi berhasil diperbarui.");
        }
    }
}
