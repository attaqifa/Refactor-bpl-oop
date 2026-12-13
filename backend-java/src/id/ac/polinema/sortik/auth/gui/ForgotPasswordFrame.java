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
    private final AuthService layananAuth;
    private final PasswordResetService layananReset;
    private final Session sesi;

    private final JTextField kolomEmail, kolomToken;
    private final JPasswordField kolomKataSandiBaru;
    private final JButton tombolMintaToken, tombolReset;

    // menyiapkan halaman lupa kata sandi
    public ForgotPasswordFrame(AuthService layananAuth, PasswordResetService layananReset, Session sesi){
        this.layananAuth = layananAuth;
        this.layananReset = layananReset;
        this.sesi = sesi;

        AuthStyle.aturJendela(this, "SORTIK - Lupa Kata Sandi");

        JPanel formulir = AuthStyle.buatForm();
        formulir.setPreferredSize(new java.awt.Dimension(500, 650));

        formulir.add(AuthStyle.buatJudul("Lupa kata sandi?"));
        AuthStyle.beriJarak(formulir, 10);
        formulir.add(AuthStyle.buatSubjudul("Buat token reset untuk akun SORTIK kamu."));
        AuthStyle.beriJarak(formulir, 30);

        kolomEmail = AuthStyle.buatKolom("nama@email.com");
        formulir.add(AuthStyle.gabungKolom(
                "Email", AuthStyle.bungkus(kolomEmail, null)));
        AuthStyle.beriJarak(formulir, 18);

        tombolMintaToken = AuthStyle.buatTombol("Kirim token reset");
        tombolMintaToken.addActionListener(aksi -> kirimToken());
        formulir.add(tombolMintaToken);

        AuthStyle.beriJarak(formulir, 22);
        kolomToken = AuthStyle.buatKolom("Masukkan token dari email simulasi");
        formulir.add(AuthStyle.gabungKolom(
                "Token Reset", AuthStyle.bungkus(kolomToken, null)));
        AuthStyle.beriJarak(formulir, 18);

        kolomKataSandiBaru = AuthStyle.buatKolomSandi("Minimal 8 karakter");
        formulir.add(AuthStyle.gabungKolom(
                "Kata Sandi Baru",
                AuthStyle.bungkus(kolomKataSandiBaru, AuthStyle.buatMata(kolomKataSandiBaru))
        ));
        AuthStyle.beriJarak(formulir, 24);

        tombolReset = AuthStyle.buatTombol("Ubah kata sandi");
        tombolReset.addActionListener(aksi -> gantiSandi());
        formulir.add(tombolReset);

        AuthStyle.beriJarak(formulir, 18);
        JButton tombolKembali = AuthStyle.buatLink("Kembali ke Masuk");
        tombolKembali.addActionListener(aksi -> keLogin());
        formulir.add(tombolKembali);

        setContentPane(AuthStyle.buatHalaman(formulir));
    }

    // meminta token reset untuk email yang dimasukkan
    private void kirimToken() {
        String email = kolomEmail.getText().trim();
        if (email.isBlank()) {
            pesanGagal("Email wajib diisi.");
            return;
        }

        try {
            layananReset.buatToken(email);
            JOptionPane.showMessageDialog(
                    this,
                    "Permintaan reset diproses. Token akan ditampilkan melalui email simulasi SORTIK.",
                    "Token reset dibuat",
                    JOptionPane.INFORMATION_MESSAGE
            );
            kolomToken.requestFocusInWindow();
        } catch (RuntimeException kesalahan) {
            pesanGagal(kesalahan.getMessage());
        }
    }

    // mengirim token dan kata sandi baru untuk diperiksa service
    private void gantiSandi() {
        String tokenReset = kolomToken.getText().trim();
        String kataSandiBaru = new String(kolomKataSandiBaru.getPassword());

        if (tokenReset.isBlank() || kataSandiBaru.isBlank()) {
            pesanGagal("Token dan kata sandi baru wajib diisi.");
            return;
        }

        try {
            layananReset.gantiSandi(tokenReset, kataSandiBaru);
            JOptionPane.showMessageDialog(
                    this,
                    "Kata sandi berhasil diperbarui. Silakan masuk kembali.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
            keLogin();
        } catch (RuntimeException kesalahan) {
            pesanGagal(kesalahan.getMessage());
        }
    }

    // kembali ke halaman login
    private void keLogin() {
        dispose();
        new LoginFrame(layananAuth, layananReset, sesi).setVisible(true);
    }

    private void pesanGagal(String pesan) {
        JOptionPane.showMessageDialog(
                this, pesan == null ? "Terjadi kesalahan." : pesan, "Lupa kata sandi", JOptionPane.ERROR_MESSAGE);
    }
}
