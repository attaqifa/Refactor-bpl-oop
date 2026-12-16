package id.ac.polinema.sortik.auth.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;

public class RegisterMenu implements Menu {
    private final ConsoleIO masukan;
    private final AuthService layananAuth;
    private final Session sesi;

    public RegisterMenu(ConsoleIO masukan, AuthService layananAuth, Session sesi) {
        this.masukan = masukan;
        this.layananAuth = layananAuth;
        this.sesi = sesi;
    }

    @Override
    public String title() {
        return "Daftar akun Pembeli";
    }

    @Override
    public void run() {
        String nama = masukan.readLine("Nama: ");
        String email = masukan.readLine("Email: ");
        String kataSandi = masukan.readLine("Kata sandi (min. 8 karakter): ");

        User pengguna = layananAuth.daftar(nama, email, kataSandi);
        sesi.masuk(pengguna);

        System.out.println("Pendaftaran berhasil. Selamat datang, " + pengguna.nama() + ".");
    }
}
