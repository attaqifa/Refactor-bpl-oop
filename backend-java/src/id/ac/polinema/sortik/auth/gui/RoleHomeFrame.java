package id.ac.polinema.sortik.auth.gui;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

// halaman sementara setelah login, menu dari modul lain bisa disambungkan di sini
public class RoleHomeFrame extends JFrame {
    private final Session session;
    private final AuthService authService;
    private final PasswordResetService resetService;

    // menampilkan halaman setelah login sesuai identitas pengguna
    public RoleHomeFrame(Session session, AuthService authService, PasswordResetService resetService) {
        this.session = session;
        this.authService = authService;
        this.resetService = resetService;

        AuthStyle.configureFrame(this, "SORTIK - Beranda");

        User user = session.getUser();
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(AuthStyle.BACKGROUND);

        JPanel content = new JPanel();
        content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));
        content.setBackground(AuthStyle.BACKGROUND);
        content.setBorder(new javax.swing.border.EmptyBorder(30, 20, 30, 20));

        JLabel title = AuthStyle.createTitle("Selamat datang, " + user.getNama() + "!");
        content.add(title);
        AuthStyle.addVerticalGap(content, 10);
        content.add(AuthStyle.createSubtitle("Kamu berhasil masuk ke SORTIK."));
        AuthStyle.addVerticalGap(content, 34);

        JPanel info = new JPanel(new BorderLayout(12, 12));
        info.setBackground(AuthStyle.WHITE);
        info.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(AuthStyle.BORDER),
                new javax.swing.border.EmptyBorder(22, 24, 22, 24)
        ));
        info.setPreferredSize(new java.awt.Dimension(560, 180));
        info.setMaximumSize(new java.awt.Dimension(560, 180));

        JLabel name = new JLabel("Nama: " + user.getNama());
        name.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 17));
        JLabel email = new JLabel("Email: " + user.getEmail());
        email.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 17));
        JLabel role = new JLabel("Role: " + user.label());
        role.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        role.setForeground(AuthStyle.NAVY);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new javax.swing.BoxLayout(details, javax.swing.BoxLayout.Y_AXIS));
        details.add(name);
        details.add(javax.swing.Box.createVerticalStrut(10));
        details.add(email);
        details.add(javax.swing.Box.createVerticalStrut(10));
        details.add(role);
        info.add(details, BorderLayout.CENTER);
        content.add(info);

        AuthStyle.addVerticalGap(content, 24);
        JLabel note = new JLabel("Menu fitur sesuai role akan terhubung saat modul kelompok tersedia.");
        note.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        note.setForeground(AuthStyle.MUTED);
        note.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        content.add(note);

        AuthStyle.addVerticalGap(content, 30);
        JButton logoutButton = AuthStyle.createPrimaryButton("Keluar");
        logoutButton.addActionListener(event -> logout());
        content.add(logoutButton);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.insets = new Insets(20, 20, 20, 20);
        root.add(content, constraints);
        setContentPane(root);
    }

    // menghapus session lalu mengembalikan pengguna ke halaman login
    private void logout() {
        session.logout();
        dispose();
        new LoginFrame(authService, resetService, session).setVisible(true);
    }
}
