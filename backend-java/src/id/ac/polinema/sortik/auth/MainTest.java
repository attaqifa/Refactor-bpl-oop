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

            UserRepository userRepository = new JdbcUserRepository(); // repository bertugas mengambil dan menyimpan data akun
            PasswordHasher passwordHasher = new Argon2PasswordHasher(); // hasher dipakai untuk membuat dan memeriksa hash kata sandi
            Session session = new Session(); // session menyimpan akun yang sedang login
            AuthService authService = new AuthService(userRepository, passwordHasher); // service ini mengatur proses login dan pendaftaran
            PasswordResetService resetService = new PasswordResetService(userRepository,  new SwingMailSender(), passwordHasher); // service ini atur proses lupa sandi

            // membuka jendela gui di jalur kerja swing
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // tampilan bawaan swing tetap bisa dipakai
                }

                new LoginFrame(authService, resetService, session).setVisible(true);
            });
        } catch (RuntimeException exception) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, exception.getMessage(), "SORTIK tidak dapat dijalankan", JOptionPane.ERROR_MESSAGE));
        }
    }
}
