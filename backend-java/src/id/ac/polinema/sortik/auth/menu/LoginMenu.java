package id.ac.polinema.sortik.auth.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;

public class LoginMenu implements Menu {
    private final ConsoleIO masukan;
    private final AuthService layananAuth;
    private final Session sesi;

    public LoginMenu(ConsoleIO masukan, AuthService layananAuth, Session sesi) {
        this.masukan = masukan;
        this.layananAuth = layananAuth;
        this.sesi = sesi;
    }

    @Override
    public String title() {
        return "Login";
    }

    @Override
    public void run() {
        String email = masukan.readLine("Email: ");
        String kataSandi = masukan.readLine("Kata sandi: ");

        User pengguna = layananAuth.masuk(email, kataSandi);
        sesi.masuk(pengguna);

        System.out.println("Login berhasil.");
    }
}
