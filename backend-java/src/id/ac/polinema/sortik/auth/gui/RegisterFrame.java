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

// halaman gui untuk pendaftaran akun pembeli
public class RegisterFrame extends JFrame {
    private final AuthService authService;
    private final PasswordResetService resetService;
    private final Session session;

    private final JTextField nameField, emailField;
    private final JPasswordField passwordField;
    private final JButton registerButton;

    // menyiapkan halaman daftar akun pembeli
    public RegisterFrame(AuthService authService, PasswordResetService resetService, Session session) {
        this.authService = authService;
        this.resetService = resetService;
        this.session = session;

        AuthStyle.configureFrame(this, "SORTIK - Daftar Akun");

        JPanel form = AuthStyle.createFormPanel();
        form.setPreferredSize(new java.awt.Dimension(500, 610));

        form.add(AuthStyle.createTitle("Daftar gratis"));
        AuthStyle.addVerticalGap(form, 10);
        form.add(AuthStyle.createSubtitle("Cukup nama, email, dan kata sandi."));
        AuthStyle.addVerticalGap(form, 30);

        nameField = AuthStyle.createTextField("Nama kamu");
        form.add(AuthStyle.createFieldGroup(
                "Nama", AuthStyle.createFieldShell(nameField, null)
        ));
        AuthStyle.addVerticalGap(form, 20);

        emailField = AuthStyle.createTextField("nama@email.com");
        form.add(AuthStyle.createFieldGroup(
                "Email", AuthStyle.createFieldShell(emailField, null)
        ));
        AuthStyle.addVerticalGap(form, 20);

        passwordField = AuthStyle.createPasswordField("Minimal 8 karakter");
        form.add(AuthStyle.createFieldGroup(
                "Kata Sandi",
                AuthStyle.createFieldShell(
                        passwordField, AuthStyle.createEyeButton(passwordField)
                )
        ));
        AuthStyle.addVerticalGap(form, 30);

        registerButton = AuthStyle.createPrimaryButton("Daftar");
        registerButton.addActionListener(event -> register());
        form.add(registerButton);

        AuthStyle.addVerticalGap(form, 24);
        JPanel loginRow = new JPanel();
        loginRow.setOpaque(false);
        loginRow.add(new javax.swing.JLabel("Sudah punya akun?"));
        JButton loginLink = AuthStyle.createLinkButton("Masuk");
        loginLink.addActionListener(event -> backToLogin());
        loginRow.add(loginLink);
        loginRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        form.add(loginRow);

        setContentPane(AuthStyle.createPage(form));

        getRootPane().setDefaultButton(registerButton);
    }

    // mengambil data form lalu meminta authservice membuat akun
    private void register() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            showError("Nama, email, dan kata sandi wajib diisi.");
            return;
        }

        setFormEnabled(false);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return authService.registerPembeli(name, email, password);
            }

            @Override
            protected void done() {
                setFormEnabled(true);
                try {
                    User user = get();
                    session.login(user);
                    JOptionPane.showMessageDialog(
                            RegisterFrame.this,
                            "Pendaftaran berhasil. Selamat datang, " + user.getNama() + "!",
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    dispose();
                    new RoleHomeFrame(session, authService, resetService).setVisible(true);
                } catch (Exception exception) {
                    showError(messageFrom(exception));
                }
            }
        }.execute();
    }

    // mencegah tombol ditekan berkali-kali saat daftar diproses
    private void setFormEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        emailField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        registerButton.setText(enabled ? "Daftar" : "Memproses...");
    }

    // kembali ke halaman login
    private void backToLogin() {
        dispose();
        new LoginFrame(authService, resetService, session).setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this,  message, "Pendaftaran gagal", JOptionPane.ERROR_MESSAGE);
    }

    private String messageFrom(Exception exception) {
        Throwable cause = exception.getCause();
        if (cause != null && cause.getMessage() != null) {
            return cause.getMessage();
        }
        return exception.getMessage() == null ? "Terjadi kesalahan saat mendaftar." : exception.getMessage();
    }
}
