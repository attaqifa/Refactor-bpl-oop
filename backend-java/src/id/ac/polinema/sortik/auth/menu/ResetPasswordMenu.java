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
        return "Lupa Password";
    }

    @Override
    public void run() {
        try {
            String email = masukan.readLine("Email akun: ");
            String kataSandi = masukan.readLine("Kata sandi baru (min. 8 karakter): ");

            layananReset.gantiSandi(email, kataSandi);
            System.out.println("Kata sandi berhasil diperbarui.");
        } catch (IllegalArgumentException kesalahan) {
            System.out.println("Gagal: " + kesalahan.getMessage());
        }
    }
}
