package id.ac.polinema.sortik.auth.gui;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// halaman gui untuk meminta token dan mengganti kata sandi
public class ForgotPasswordFrame extends JFrame {
    private final AuthService authService;
    private final PasswordResetService resetService;
    private final Session session;

    private final JTextField emailField, tokenField;
    private final JPasswordField newPasswordField;
    private final JButton requestButton, resetButton;

    // menyiapkan halaman lupa kata sandi
    public ForgotPasswordFrame(AuthService authService, PasswordResetService resetService, Session session){
        this.authService = authService;
        this.resetService = resetService;
        this.session = session;

        AuthStyle.configureFrame(this, "SORTIK - Lupa Kata Sandi");

        JPanel form = AuthStyle.createFormPanel();
        form.setPreferredSize(new java.awt.Dimension(500, 650));

        form.add(AuthStyle.createTitle("Lupa kata sandi?"));
        AuthStyle.addVerticalGap(form, 10);
        form.add(AuthStyle.createSubtitle("Buat token reset untuk akun SORTIK kamu."));
        AuthStyle.addVerticalGap(form, 30);

        emailField = AuthStyle.createTextField("nama@email.com");
        form.add(AuthStyle.createFieldGroup(
                "Email", AuthStyle.createFieldShell(emailField, null)));
        AuthStyle.addVerticalGap(form, 18);

        requestButton = AuthStyle.createPrimaryButton("Kirim token reset");
        requestButton.addActionListener(event -> requestToken());
        form.add(requestButton);

        AuthStyle.addVerticalGap(form, 22);
        tokenField = AuthStyle.createTextField("Masukkan token dari email simulasi");
        form.add(AuthStyle.createFieldGroup(
                "Token Reset", AuthStyle.createFieldShell(tokenField, null)));
        AuthStyle.addVerticalGap(form, 18);

        newPasswordField = AuthStyle.createPasswordField("Minimal 8 karakter");
        form.add(AuthStyle.createFieldGroup(
                "Kata Sandi Baru",
                AuthStyle.createFieldShell(newPasswordField, AuthStyle.createEyeButton(newPasswordField))
        ));
        AuthStyle.addVerticalGap(form, 24);

        resetButton = AuthStyle.createPrimaryButton("Ubah kata sandi");
        resetButton.addActionListener(event -> resetPassword());
        form.add(resetButton);

        AuthStyle.addVerticalGap(form, 18);
        JButton backButton = AuthStyle.createLinkButton("Kembali ke Masuk");
        backButton.addActionListener(event -> backToLogin());
        form.add(backButton);

        setContentPane(AuthStyle.createPage(form));
    }

    // meminta token reset untuk email yang dimasukkan
    private void requestToken() {
        String email = emailField.getText().trim();
        if (email.isBlank()) {
            showError("Email wajib diisi.");
            return;
        }

        try {
            resetService.requestReset(email);
            JOptionPane.showMessageDialog(
                    this,
                    "Permintaan reset diproses. Token akan ditampilkan melalui email simulasi SORTIK.",
                    "Token reset dibuat",
                    JOptionPane.INFORMATION_MESSAGE
            );
            tokenField.requestFocusInWindow();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    // mengirim token dan kata sandi baru untuk diperiksa service
    private void resetPassword() {
        String token = tokenField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());

        if (token.isBlank() || newPassword.isBlank()) {
            showError("Token dan kata sandi baru wajib diisi.");
            return;
        }

        try {
            resetService.resetPassword(token, newPassword);
            JOptionPane.showMessageDialog(
                    this,
                    "Kata sandi berhasil diperbarui. Silakan masuk kembali.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
            backToLogin();
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    // kembali ke halaman login
    private void backToLogin() {
        dispose();
        new LoginFrame(authService, resetService, session).setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message == null ? "Terjadi kesalahan." : message, "Lupa kata sandi", JOptionPane.ERROR_MESSAGE);
    }
}
