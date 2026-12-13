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
    private final AuthService layananAuth;
    private final PasswordResetService layananReset;
    private final Session sesi;

    private final JTextField kolomNama, kolomEmail;
    private final JPasswordField kolomKataSandi;
    private final JButton tombolDaftar;

    // menyiapkan halaman daftar akun pembeli
    public RegisterFrame(AuthService layananAuth, PasswordResetService layananReset, Session sesi) {
        this.layananAuth = layananAuth;
        this.layananReset = layananReset;
        this.sesi = sesi;

        AuthStyle.aturJendela(this, "SORTIK - Daftar Akun");

        JPanel formulir = AuthStyle.buatForm();
        formulir.setPreferredSize(new java.awt.Dimension(500, 610));

        formulir.add(AuthStyle.buatJudul("Daftar gratis"));
        AuthStyle.beriJarak(formulir, 10);
        formulir.add(AuthStyle.buatSubjudul("Cukup nama, email, dan kata sandi."));
        AuthStyle.beriJarak(formulir, 30);

        kolomNama = AuthStyle.buatKolom("Nama kamu");
        formulir.add(AuthStyle.gabungKolom(
                "Nama", AuthStyle.bungkus(kolomNama, null)
        ));
        AuthStyle.beriJarak(formulir, 20);

        kolomEmail = AuthStyle.buatKolom("nama@email.com");
        formulir.add(AuthStyle.gabungKolom(
                "Email", AuthStyle.bungkus(kolomEmail, null)
        ));
        AuthStyle.beriJarak(formulir, 20);

        kolomKataSandi = AuthStyle.buatKolomSandi("Minimal 8 karakter");
        formulir.add(AuthStyle.gabungKolom(
                "Kata Sandi",
                AuthStyle.bungkus(
                        kolomKataSandi, AuthStyle.buatMata(kolomKataSandi)
                )
        ));
        AuthStyle.beriJarak(formulir, 30);

        tombolDaftar = AuthStyle.buatTombol("Daftar");
        tombolDaftar.addActionListener(aksi -> daftar());
        formulir.add(tombolDaftar);

        AuthStyle.beriJarak(formulir, 24);
        JPanel barisMasuk = new JPanel();
        barisMasuk.setOpaque(false);
        barisMasuk.add(new javax.swing.JLabel("Sudah punya akun?"));
        JButton tautanMasuk = AuthStyle.buatLink("Masuk");
        tautanMasuk.addActionListener(aksi -> keLogin());
        barisMasuk.add(tautanMasuk);
        barisMasuk.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        formulir.add(barisMasuk);

        setContentPane(AuthStyle.buatHalaman(formulir));

        getRootPane().setDefaultButton(tombolDaftar);
    }

    // mengambil data form lalu meminta authservice membuat akun
    private void daftar() {
        String nama = kolomNama.getText().trim();
        String email = kolomEmail.getText().trim();
        String kataSandi = new String(kolomKataSandi.getPassword());

        if (nama.isBlank() || email.isBlank() || kataSandi.isBlank()) {
            pesanGagal("Nama, email, dan kata sandi wajib diisi.");
            return;
        }

        aturForm(false);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return layananAuth.daftar(nama, email, kataSandi);
            }

            @Override
            protected void done() {
                aturForm(true);
                try {
                    User pengguna = get();
                    sesi.masuk(pengguna);
                    JOptionPane.showMessageDialog(
                            RegisterFrame.this,
                            "Pendaftaran berhasil. Selamat datang, " + pengguna.nama() + "!",
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    dispose();
                    new RoleHomeFrame(sesi, layananAuth, layananReset).setVisible(true);
                } catch (Exception kesalahan) {
                    pesanGagal(pesanError(kesalahan));
                }
            }
        }.execute();
    }

    // mencegah tombol ditekan berkali-kali saat daftar diproses
    private void aturForm(boolean aktif) {
        kolomNama.setEnabled(aktif);
        kolomEmail.setEnabled(aktif);
        kolomKataSandi.setEnabled(aktif);
        tombolDaftar.setEnabled(aktif);
        tombolDaftar.setText(aktif ? "Daftar" : "Memproses...");
    }

    // kembali ke halaman login
    private void keLogin() {
        dispose();
        new LoginFrame(layananAuth, layananReset, sesi).setVisible(true);
    }

    private void pesanGagal(String pesan) {
        JOptionPane.showMessageDialog(this,  pesan, "Pendaftaran gagal", JOptionPane.ERROR_MESSAGE);
    }

    private String pesanError(Exception kesalahan) {
        Throwable penyebab = kesalahan.getCause();
        if (penyebab != null && penyebab.getMessage() != null) {
            return penyebab.getMessage();
        }
        return kesalahan.getMessage() == null ? "Terjadi kesalahan saat mendaftar." : kesalahan.getMessage();
    }
}
