package id.ac.polinema.sortik.auth.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

// kumpulan warna dan pengaturan tampilan biar semua halaman seragam
public final class AuthStyle {
    public static final Color BACKGROUND = new Color(246, 244, 240), WHITE = Color.WHITE, NAVY = new Color(20, 35, 61);
    public static final Color TEXT = new Color(30, 39, 52), MUTED = new Color(105, 111, 119), BORDER = new Color(213, 210, 202);

    private static final Font FIELD_FONT = new Font("SansSerif", Font.PLAIN, 16);
    private AuthStyle() {}

    // mengatur ukuran dan posisi jendela
    public static void configureFrame(JFrame frame, String title) {
        frame.setTitle(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 720);
        frame.setMinimumSize(new Dimension(680, 600));
        frame.setLocationRelativeTo(null);
    }

    // membuat latar halaman dan menaruh form tepat di tengah
    public static JPanel createPage(JPanel form) {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        page.add(form);
        return page;
    }

    // membuat kartu putih untuk menampung isi form
    public static JPanel createFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(28, 32, 28, 32)));
        form.setPreferredSize(new Dimension(500, 560));
        form.setMaximumSize(new Dimension(520, 700));
        return form;
    }

    public static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 30));
        label.setForeground(TEXT);
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    public static JLabel createSubtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 15));
        label.setForeground(MUTED);
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    // membuat label kecil di atas kolom input
    private static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(TEXT);
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    // membuat kolom teks biasa
    public static JTextField createTextField(String hint) {
        JTextField field = new JTextField();
        field.setFont(FIELD_FONT);
        field.setForeground(TEXT);
        field.setCaretColor(NAVY);
        field.setToolTipText(hint);
        field.setBorder(new EmptyBorder(8, 4, 8, 4));
        field.setBackground(WHITE);
        return field;
    }

    // membuat kolom kata sandi
    public static JPasswordField createPasswordField(String hint) {
        JPasswordField field = new JPasswordField();
        field.setFont(FIELD_FONT);
        field.setForeground(TEXT);
        field.setCaretColor(NAVY);
        field.setToolTipText(hint);
        field.setBorder(new EmptyBorder(8, 4, 8, 4));
        field.setBackground(WHITE);
        return field;
    }

    // membungkus kolom input dengan garis tipis dan tombol tambahan kalau ada
    public static JPanel createFieldShell(JComponent field, JButton trailingButton) {
        JPanel shell = new JPanel(new BorderLayout(8, 0));
        shell.setBackground(WHITE);
        shell.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(3, 12, 3, 8)));
        shell.setPreferredSize(new Dimension(430, 48));
        shell.setMaximumSize(new Dimension(430, 48));
        shell.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        shell.add(field, BorderLayout.CENTER);

        if (trailingButton != null) {
            trailingButton.setForeground(NAVY);
            trailingButton.setBackground(WHITE);
            trailingButton.setBorder(new EmptyBorder(4, 8, 4, 8));
            trailingButton.setContentAreaFilled(false);
            trailingButton.setFocusPainted(false);
            trailingButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            shell.add(trailingButton, BorderLayout.EAST);
        }
        return shell;
    }

    // membuat tombol utama untuk masuk, daftar, dan reset kata sandi
    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);

        // biar tampilan tombol tidak mengikuti efek bawaan windows
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(WHITE);
        button.setBackground(NAVY);

        // biar warna tombol tetap navy
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);

        // biar tombol tetap memenuhi lebar form
        button.setPreferredSize(new Dimension(430, 48));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        return button;
    }

    // membuat tombol teks untuk pindah halaman
    public static JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(NAVY);
        button.setBorder(new EmptyBorder(6, 8, 6, 8));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // membuat tombol untuk melihat atau menyembunyikan kata sandi
    public static JButton createEyeButton(JPasswordField field) {
        JButton eye = new JButton("◉");
        char hiddenCharacter = field.getEchoChar();
        eye.setToolTipText("Lihat atau sembunyikan kata sandi");
        eye.addActionListener(event -> {
            boolean hidden = field.getEchoChar() != 0;
            field.setEchoChar(hidden ? (char) 0 : hiddenCharacter);
            eye.setText(hidden ? "◎" : "◉");
        });
        return eye;
    }

    // menggabungkan label dan kolom input jadi satu bagian form
    public static JPanel createFieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(WHITE);
        group.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        group.add(createFieldLabel(labelText));
        group.add(Box.createVerticalStrut(7));
        group.add(field);
        return group;
    }

    // memberi jarak antar bagian form
    public static void addVerticalGap(JPanel panel, int height) {
        panel.add(Box.createVerticalStrut(height));
    }
}
