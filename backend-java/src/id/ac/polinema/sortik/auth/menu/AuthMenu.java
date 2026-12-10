
package id.ac.polinema.sortik.auth.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;

// menu autentikasi versi terminal yang tetap disimpan di project
public class AuthMenu implements Menu {

    private final ConsoleIO io;
    private final AuthService authService;
    private final PasswordResetService resetService;
    private final Session session;

    public AuthMenu(ConsoleIO io, AuthService authService, PasswordResetService resetService, Session session) {
        this.io = io;
        this.authService = authService;
        this.resetService = resetService;
        this.session = session;
    }

    @Override
    public String title() {
        return "Autentikasi SORTIK";
    }

    @Override
    // menu auth versi terminal, halaman utama aplikasi sekarang memakai gui
    public void run() {
        boolean running = true;

        while (running && !session.isLoggedIn()) {
            System.out.println("\n=== AUTH SORTIK ===");
            System.out.println("1. Login");
            System.out.println("2. Daftar akun Pembeli");
            System.out.println("3. Lupa kata sandi");
            System.out.println("0. Keluar");

            int choice = io.readInt("Pilih: ");

            try {
                switch (choice) {
                    case 1:
                        login();
                        break;
                    case 2:
                        register();
                        break;
                    case 3:
                        forgotPassword();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Pilihan tidak tersedia.");
                }
            } catch (RuntimeException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }

        if (session.isLoggedIn()) {
            showSession();
        }
    }

    // mengambil email dan kata sandi lalu meminta service memeriksanya
    private void login() {
        String email = io.readLine("Email: ");
        String password = io.readLine("Kata sandi: ");
        User user = authService.login(email, password);

        session.login(user);
        System.out.println("Login berhasil.");
    }

    // mengambil data pendaftaran dan membuat akun pembeli
    private void register() {
        String nama = io.readLine("Nama: ");
        String email = io.readLine("Email: ");
        String password = io.readLine(
                "Kata sandi (min. 8 karakter): "
        );

        User user = authService.registerPembeli(
                nama,
                email,
                password
        );
        session.login(user);

        System.out.println("Pendaftaran berhasil. Selamat datang, " + user.getNama() + ".");
    }

    // menjalankan permintaan token dan penggantian kata sandi
    private void forgotPassword() {
        String email = io.readLine("Email akun: ");
        resetService.requestReset(email);

        System.out.println("Jika email terdaftar, token reset telah dibuat.");
        if (io.confirm("Apakah ingin langsung memasukkan token sekarang?")) {
            String token = io.readLine("Token reset: ");
            String password = io.readLine("Kata sandi baru (min. 8 karakter): ");
            resetService.resetPassword(token, password);
            System.out.println("Kata sandi berhasil diperbarui.");
        }
    }

    // menampilkan identitas pengguna yang berhasil login
    private void showSession() {
        User user = session.getUser();

        System.out.println("\nLogin berhasil!");
        System.out.println("Nama: " + user.getNama());
        System.out.println("Role: " + user.label());
    }
}
