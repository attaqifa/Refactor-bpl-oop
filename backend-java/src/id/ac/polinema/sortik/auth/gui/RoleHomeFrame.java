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
    private final Session sesi;
    private final AuthService layananAuth;
    private final PasswordResetService layananReset;

    // menampilkan halaman setelah login sesuai identitas pengguna
    public RoleHomeFrame(Session sesi, AuthService layananAuth, PasswordResetService layananReset) {
        this.sesi = sesi;
        this.layananAuth = layananAuth;
        this.layananReset = layananReset;

        AuthStyle.aturJendela(this, "SORTIK - Beranda");

        User pengguna = sesi.getUser();
        JPanel panelUtama = new JPanel(new GridBagLayout());
        panelUtama.setBackground(AuthStyle.BACKGROUND);

        JPanel isiPanel = new JPanel();
        isiPanel.setLayout(new javax.swing.BoxLayout(isiPanel, javax.swing.BoxLayout.Y_AXIS));
        isiPanel.setBackground(AuthStyle.BACKGROUND);
        isiPanel.setBorder(new javax.swing.border.EmptyBorder(30, 20, 30, 20));

        JLabel title = AuthStyle.buatJudul("Selamat datang, " + pengguna.nama() + "!");
        isiPanel.add(title);
        AuthStyle.beriJarak(isiPanel, 10);
        isiPanel.add(AuthStyle.buatSubjudul("Kamu berhasil masuk ke SORTIK."));
        AuthStyle.beriJarak(isiPanel, 34);

        JPanel panelInfo = new JPanel(new BorderLayout(12, 12));
        panelInfo.setBackground(AuthStyle.WHITE);
        panelInfo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(AuthStyle.BORDER),
                new javax.swing.border.EmptyBorder(22, 24, 22, 24)
        ));
        panelInfo.setPreferredSize(new java.awt.Dimension(560, 180));
        panelInfo.setMaximumSize(new java.awt.Dimension(560, 180));

        JLabel labelNama = new JLabel("Nama: " + pengguna.nama());
        labelNama.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 17));
        JLabel labelEmail = new JLabel("Email: " + pengguna.email());
        labelEmail.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 17));
        JLabel labelPeran = new JLabel("Role: " + pengguna.label());
        labelPeran.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        labelPeran.setForeground(AuthStyle.NAVY);

        JPanel rincianPengguna = new JPanel();
        rincianPengguna.setOpaque(false);
        rincianPengguna.setLayout(new javax.swing.BoxLayout(rincianPengguna, javax.swing.BoxLayout.Y_AXIS));
        rincianPengguna.add(labelNama);
        rincianPengguna.add(javax.swing.Box.createVerticalStrut(10));
        rincianPengguna.add(labelEmail);
        rincianPengguna.add(javax.swing.Box.createVerticalStrut(10));
        rincianPengguna.add(labelPeran);
        panelInfo.add(rincianPengguna, BorderLayout.CENTER);
        isiPanel.add(panelInfo);

        AuthStyle.beriJarak(isiPanel, 24);
        JLabel note = new JLabel("Menu fitur sesuai role akan terhubung saat modul kelompok tersedia.");
        note.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        note.setForeground(AuthStyle.MUTED);
        note.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isiPanel.add(note);

        AuthStyle.beriJarak(isiPanel, 30);
        JButton tombolKeluar = AuthStyle.buatTombol("Keluar");
        tombolKeluar.addActionListener(aksi -> keluar());
        isiPanel.add(tombolKeluar);

        GridBagConstraints pengaturanPosisi = new GridBagConstraints();
        pengaturanPosisi.gridx = 0;
        pengaturanPosisi.gridy = 0;
        pengaturanPosisi.weightx = 1;
        pengaturanPosisi.weighty = 1;
        pengaturanPosisi.insets = new Insets(20, 20, 20, 20);
        panelUtama.add(isiPanel, pengaturanPosisi);
        setContentPane(panelUtama);
    }

    // menghapus session lalu mengembalikan pengguna ke halaman login
    private void keluar() {
        sesi.keluar();
        dispose();
        new LoginFrame(layananAuth, layananReset, sesi).setVisible(true);
    }
}
