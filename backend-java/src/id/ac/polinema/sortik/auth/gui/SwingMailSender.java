package id.ac.polinema.sortik.auth.gui;

import id.ac.polinema.sortik.auth.mail.MailSender;
import java.awt.BorderLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// menampilkan token reset lewat jendela aplikasi
public class SwingMailSender implements MailSender {
    @Override
    public void kirim(String penerima, String judulPesan, String isiPesan) {
        // mengambil token dari pesan reset
        int posisi = isiPesan.lastIndexOf(": ");
        String tokenReset = isiPesan.substring(posisi + 2).trim();
        // menyiapkan kolom token agar bisa dilihat
        JTextField kolomToken = new JTextField(tokenReset, 45);
        kolomToken.setEditable(false);
        // membuat tombol salin token
        JButton tombolSalin = new JButton("Salin Token");

        tombolSalin.addActionListener(aksi -> {
            // menyalin token ke clipboard
            StringSelection teksSalinan = new StringSelection(tokenReset);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(teksSalinan, null);
            tombolSalin.setText("Tersalin!");
        });

        // mengatur tampilan dialog token
        JPanel panelPesan = new JPanel(new BorderLayout(8, 10));
        panelPesan.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelPesan.add(new JLabel("Token reset untuk " + penerima), BorderLayout.NORTH);
        panelPesan.add(kolomToken, BorderLayout.CENTER);
        panelPesan.add(tombolSalin, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(null, panelPesan, judulPesan, JOptionPane.INFORMATION_MESSAGE);
    }
}
