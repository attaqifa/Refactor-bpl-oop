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
    private final AuthService layananAuth;
    private final PasswordResetService layananReset;
    private final Session sesi;

    private final JTextField kolomEmail;
    private final JPasswordField kolomKataSandi;
    private final JButton tombolMasuk;

    // menyiapkan halaman login dan menerima service yang dibutuhkan
    public LoginFrame(AuthService layananAuth, PasswordResetService layananReset, Session sesi) {
        this.layananAuth = layananAuth;
        this.layananReset = layananReset;
        this.sesi = sesi;

        AuthStyle.aturJendela(this, "SORTIK - Masuk");

        JPanel formulir = AuthStyle.buatForm();
        formulir.setPreferredSize(new java.awt.Dimension(500, 560));

        formulir.add(AuthStyle.buatJudul("Masuk"));
        AuthStyle.beriJarak(formulir, 10);
        formulir.add(AuthStyle.buatSubjudul("Masuk untuk melanjutkan ke SORTIK."));
        AuthStyle.beriJarak(formulir, 34);

        kolomEmail = AuthStyle.buatKolom("nama@email.com");
        formulir.add(AuthStyle.gabungKolom(
            "Email", AuthStyle.bungkus(kolomEmail, null)));
        AuthStyle.beriJarak(formulir, 24);

        kolomKataSandi = AuthStyle.buatKolomSandi("Kata sandi");
        formulir.add(AuthStyle.gabungKolom(
                "Kata Sandi",
                AuthStyle.bungkus(kolomKataSandi, AuthStyle.buatMata(kolomKataSandi))
        ));
        AuthStyle.beriJarak(formulir, 26);

        tombolMasuk = AuthStyle.buatTombol("Masuk");
        tombolMasuk.addActionListener(aksi -> masuk());
        formulir.add(tombolMasuk);

        AuthStyle.beriJarak(formulir, 8);
        JButton tombolLupaKataSandi = AuthStyle.buatLink("Lupa kata sandi?");
        tombolLupaKataSandi.addActionListener(aksi -> {
            dispose();
            new ForgotPasswordFrame(layananAuth, layananReset, sesi).setVisible(true);
        });
        formulir.add(tombolLupaKataSandi);

        AuthStyle.beriJarak(formulir, 12);
        formulir.add(new javax.swing.JSeparator());
        AuthStyle.beriJarak(formulir, 12);

        JPanel barisDaftar = new JPanel();
        barisDaftar.setOpaque(false);
        barisDaftar.add(new javax.swing.JLabel("Belum punya akun?"));
        JButton tombolDaftar = AuthStyle.buatLink("Daftar gratis");
        tombolDaftar.addActionListener(aksi -> {
            dispose();
            new RegisterFrame(layananAuth, layananReset, sesi).setVisible(true);
        });
        barisDaftar.add(tombolDaftar);
        barisDaftar.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        formulir.add(barisDaftar);

        setContentPane(AuthStyle.buatHalaman(formulir));

        getRootPane().setDefaultButton(tombolMasuk);
    }

    // mengambil input lalu meminta authservice memproses login
    private void masuk() {
        String email = kolomEmail.getText().trim();
        String kataSandi = new String(kolomKataSandi.getPassword());

        if (email.isBlank() || kataSandi.isBlank()) {
            pesanGagal("Email dan kata sandi wajib diisi.");
            return;
        }

        aturForm(false);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return layananAuth.masuk(email, kataSandi);
            }

            @Override
            protected void done() {
                aturForm(true);
                try {
                    User pengguna = get();
                    sesi.masuk(pengguna);
                    dispose();
                    new RoleHomeFrame(sesi, layananAuth, layananReset).setVisible(true);
                } catch (Exception kesalahan) {
                    pesanGagal(pesanError(kesalahan));
                }
            }
        }.execute();
    }

    // menonaktifkan tombol sementara saat proses login berjalan
    private void aturForm(boolean aktif) {
        kolomEmail.setEnabled(aktif);
        kolomKataSandi.setEnabled(aktif);
        tombolMasuk.setEnabled(aktif);
        tombolMasuk.setText(aktif ? "Masuk" : "Memproses...");
    }

    // menampilkan pesan kalau login gagal
    private void pesanGagal(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Login gagal", JOptionPane.ERROR_MESSAGE);
    }

    private String pesanError(Exception kesalahan) {
        Throwable penyebab = kesalahan.getCause();
        if (penyebab != null && penyebab.getMessage() != null) {
            return penyebab.getMessage();
        }
        return kesalahan.getMessage() == null ? "Terjadi kesalahan saat login." : kesalahan.getMessage();
    }
}
