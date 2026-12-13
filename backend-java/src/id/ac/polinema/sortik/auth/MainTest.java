package id.ac.polinema.sortik.auth;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.gui.LoginFrame;
import id.ac.polinema.sortik.auth.gui.SwingMailSender;
import id.ac.polinema.sortik.auth.repository.JdbcUserRepository;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import id.ac.polinema.sortik.auth.service.Argon2PasswordHasher;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordHasher;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import id.ac.polinema.sortik.core.Database;
import id.ac.polinema.sortik.core.Env;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainTest {
    public static void main(String[] args) {
        try {
            // menyiapkan koneksi database sebelum halaman gui dibuka
            Database.init(new Env(".env"));

            UserRepository repositoriPengguna = new JdbcUserRepository(); // repositori bertugas mengambil dan menyimpan data akun
            PasswordHasher pengolahHashSandi = new Argon2PasswordHasher(); // pengolah hash dipakai untuk membuat dan memeriksa kata sandi
            Session sesi = new Session(); // sesi menyimpan akun yang sedang masuk
            AuthService layananAuth = new AuthService(repositoriPengguna, pengolahHashSandi); // layanan ini mengatur proses masuk dan pendaftaran
            PasswordResetService layananReset = new PasswordResetService(repositoriPengguna,  new SwingMailSender(), pengolahHashSandi); // layanan ini mengatur proses lupa kata sandi

            // membuka jendela gui di jalur kerja swing
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // tampilan bawaan swing tetap bisa dipakai
                }

                new LoginFrame(layananAuth, layananReset, sesi).setVisible(true);
            });
        } catch (RuntimeException kesalahan) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, kesalahan.getMessage(), "SORTIK tidak dapat dijalankan", JOptionPane.ERROR_MESSAGE));
        }
    }
}
