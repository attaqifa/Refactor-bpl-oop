
package id.ac.polinema.sortik.auth.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;

// menu autentikasi versi terminal yang tetap disimpan di project
public class AuthMenu implements Menu {

    private final ConsoleIO masukan;
    private final AuthService layananAuth;
    private final PasswordResetService layananReset;
    private final Session sesi;

    public AuthMenu(ConsoleIO masukan, AuthService layananAuth, PasswordResetService layananReset, Session sesi) {
        this.masukan = masukan;
        this.layananAuth = layananAuth;
        this.layananReset = layananReset;
        this.sesi = sesi;
    }

    @Override
    public String title() {
        return "Autentikasi SORTIK";
    }

    @Override
    // menu auth versi terminal, halaman utama aplikasi sekarang memakai gui
    public void run() {
        boolean sedangBerjalan = true;

        while (sedangBerjalan && !sesi.sudahMasuk()) {
            System.out.println("\n=== AUTH SORTIK ===");
            System.out.println("1. Login");
            System.out.println("2. Daftar akun Pembeli");
            System.out.println("3. Lupa kata sandi");
            System.out.println("0. Keluar");

            int pilihan = masukan.readInt("Pilih: ");

            try {
                switch (pilihan) {
                    case 1:
                        masuk();
                        break;
                    case 2:
                        daftar();
                        break;
                    case 3:
                        lupaSandi();
                        break;
                    case 0:
                        sedangBerjalan = false;
                        break;
                    default:
                        System.out.println("Pilihan tidak tersedia.");
                }
            } catch (RuntimeException kesalahan) {
                System.out.println("Gagal: " + kesalahan.getMessage());
            }
        }

        if (sesi.sudahMasuk()) {
            tampilSesi();
        }
    }

    // mengambil email dan kata sandi lalu meminta service memeriksanya
    private void masuk() {
        String email = masukan.readLine("Email: ");
        String kataSandi = masukan.readLine("Kata sandi: ");
        User pengguna = layananAuth.masuk(email, kataSandi);

        sesi.masuk(pengguna);
        System.out.println("Login berhasil.");
    }

    // mengambil data pendaftaran dan membuat akun pembeli
    private void daftar() {
        String nama = masukan.readLine("Nama: ");
        String email = masukan.readLine("Email: ");
        String kataSandi = masukan.readLine(
                "Kata sandi (min. 8 karakter): "
        );

        User pengguna = layananAuth.daftar(
                nama,
                email,
                kataSandi
        );
        sesi.masuk(pengguna);

        System.out.println("Pendaftaran berhasil. Selamat datang, " + pengguna.nama() + ".");
    }

    // menjalankan permintaan token dan penggantian kata sandi
    private void lupaSandi() {
        String email = masukan.readLine("Email akun: ");
        layananReset.buatToken(email);

        System.out.println("Jika email terdaftar, token reset telah dibuat.");
        if (masukan.confirm("Apakah ingin langsung memasukkan token sekarang?")) {
            String tokenReset = masukan.readLine("Token reset: ");
            String kataSandi = masukan.readLine("Kata sandi baru (min. 8 karakter): ");
            layananReset.gantiSandi(tokenReset, kataSandi);
            System.out.println("Kata sandi berhasil diperbarui.");
        }
    }

    // menampilkan identitas pengguna yang berhasil login
    private void tampilSesi() {
        User pengguna = sesi.getUser();

        System.out.println("\nLogin berhasil!");
        System.out.println("Nama: " + pengguna.nama());
        System.out.println("Role: " + pengguna.label());
    }
}
