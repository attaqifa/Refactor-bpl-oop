package id.ac.polinema.sortik.auth.gui;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

// halaman gui untuk pengguna masuk ke akun sortik
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final PasswordResetService resetService;
    private final Session session;

    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JButton loginButton;

    // menyiapkan halaman login dan menerima service yang dibutuhkan
    public LoginFrame(AuthService authService, PasswordResetService resetService, Session session) {
        this.authService = authService;
        this.resetService = resetService;
        this.session = session;

        AuthStyle.configureFrame(this, "SORTIK - Masuk");

        JPanel form = AuthStyle.createFormPanel();
        form.setPreferredSize(new java.awt.Dimension(500, 560));

        form.add(AuthStyle.createTitle("Masuk"));
        AuthStyle.addVerticalGap(form, 10);
        form.add(AuthStyle.createSubtitle("Masuk untuk melanjutkan ke SORTIK."));
        AuthStyle.addVerticalGap(form, 34);

        emailField = AuthStyle.createTextField("nama@email.com");
        form.add(AuthStyle.createFieldGroup(
            "Email", AuthStyle.createFieldShell(emailField, null)));
        AuthStyle.addVerticalGap(form, 24);

        passwordField = AuthStyle.createPasswordField("Kata sandi");
        form.add(AuthStyle.createFieldGroup(
                "Kata Sandi",
                AuthStyle.createFieldShell(passwordField, AuthStyle.createEyeButton(passwordField))
        ));
        AuthStyle.addVerticalGap(form, 26);

        loginButton = AuthStyle.createPrimaryButton("Masuk");
        loginButton.addActionListener(event -> login());
        form.add(loginButton);

        AuthStyle.addVerticalGap(form, 8);
        JButton forgotButton = AuthStyle.createLinkButton("Lupa kata sandi?");
        forgotButton.addActionListener(event -> {
            dispose();
            new ForgotPasswordFrame(authService, resetService, session).setVisible(true);
        });
        form.add(forgotButton);

        AuthStyle.addVerticalGap(form, 12);
        form.add(new javax.swing.JSeparator());
        AuthStyle.addVerticalGap(form, 12);

        JPanel registerRow = new JPanel();
        registerRow.setOpaque(false);
        registerRow.add(new javax.swing.JLabel("Belum punya akun?"));
        JButton registerButton = AuthStyle.createLinkButton("Daftar gratis");
        registerButton.addActionListener(event -> {
            dispose();
            new RegisterFrame(authService, resetService, session).setVisible(true);
        });
        registerRow.add(registerButton);
        registerRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        form.add(registerRow);

        setContentPane(AuthStyle.createPage(form));

        getRootPane().setDefaultButton(loginButton);
    }

    // mengambil input lalu meminta authservice memproses login
    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isBlank() || password.isBlank()) {
            showError("Email dan kata sandi wajib diisi.");
            return;
        }

        setFormEnabled(false);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return authService.login(email, password);
            }

            @Override
            protected void done() {
                setFormEnabled(true);
                try {
                    User user = get();
                    session.login(user);
                    dispose();
                    new RoleHomeFrame(session, authService, resetService).setVisible(true);
                } catch (Exception exception) {
                    showError(messageFrom(exception));
                }
            }
        }.execute();
    }

    // menonaktifkan tombol sementara saat proses login berjalan
    private void setFormEnabled(boolean enabled) {
        emailField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        loginButton.setText(enabled ? "Masuk" : "Memproses...");
    }

    // menampilkan pesan kalau login gagal
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login gagal", JOptionPane.ERROR_MESSAGE);
    }

    private String messageFrom(Exception exception) {
        Throwable cause = exception.getCause();
        if (cause != null && cause.getMessage() != null) {
            return cause.getMessage();
        }
        return exception.getMessage() == null ? "Terjadi kesalahan saat login." : exception.getMessage();
    }
}
