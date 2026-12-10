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
    public void send(String recipient, String subject, String message) {
        // mengambil token dari pesan reset
        int posisi = message.lastIndexOf(": ");
        String token = message.substring(posisi + 2).trim();
        // menyiapkan kolom token agar bisa dilihat
        JTextField tokenField = new JTextField(token, 45);
        tokenField.setEditable(false);
        // membuat tombol salin token
        JButton copyButton = new JButton("Salin Token");

        copyButton.addActionListener(event -> {
            // menyalin token ke clipboard
            StringSelection selection = new StringSelection(token);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            copyButton.setText("Tersalin!");
        });

        // mengatur tampilan dialog token
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Token reset untuk " + recipient), BorderLayout.NORTH);
        panel.add(tokenField, BorderLayout.CENTER);
        panel.add(copyButton, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(null, panel, subject, JOptionPane.INFORMATION_MESSAGE);
    }
}
