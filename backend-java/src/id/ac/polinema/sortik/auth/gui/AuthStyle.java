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
    public static void aturJendela(JFrame frame, String title) {
        frame.setTitle(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 720);
        frame.setMinimumSize(new Dimension(680, 600));
        frame.setLocationRelativeTo(null);
    }

    // membuat latar halaman dan menaruh form tepat di tengah
    public static JPanel buatHalaman(JPanel formulir) {
        JPanel halaman = new JPanel(new GridBagLayout());
        halaman.setBackground(BACKGROUND);
        halaman.setBorder(new EmptyBorder(24, 24, 24, 24));
        halaman.add(formulir);
        return halaman;
    }

    // membuat kartu putih untuk menampung isi form
    public static JPanel buatForm() {
        JPanel formulir = new JPanel();
        formulir.setLayout(new BoxLayout(formulir, BoxLayout.Y_AXIS));
        formulir.setBackground(WHITE);
        formulir.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(28, 32, 28, 32)));
        formulir.setPreferredSize(new Dimension(500, 560));
        formulir.setMaximumSize(new Dimension(520, 700));
        return formulir;
    }

    public static JLabel buatJudul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.BOLD, 30));
        label.setForeground(TEXT);
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    public static JLabel buatSubjudul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.PLAIN, 15));
        label.setForeground(MUTED);
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    // membuat label kecil di atas kolom input
    private static JLabel buatLabel(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(TEXT);
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    // membuat kolom teks biasa
    public static JTextField buatKolom(String hint) {
        JTextField kolom = new JTextField();
        kolom.setFont(FIELD_FONT);
        kolom.setForeground(TEXT);
        kolom.setCaretColor(NAVY);
        kolom.setToolTipText(hint);
        kolom.setBorder(new EmptyBorder(8, 4, 8, 4));
        kolom.setBackground(WHITE);
        return kolom;
    }

    // membuat kolom kata sandi
    public static JPasswordField buatKolomSandi(String hint) {
        JPasswordField kolom = new JPasswordField();
        kolom.setFont(FIELD_FONT);
        kolom.setForeground(TEXT);
        kolom.setCaretColor(NAVY);
        kolom.setToolTipText(hint);
        kolom.setBorder(new EmptyBorder(8, 4, 8, 4));
        kolom.setBackground(WHITE);
        return kolom;
    }

    // membungkus kolom input dengan garis tipis dan tombol tambahan kalau ada
    public static JPanel bungkus(JComponent kolom, JButton tombolSamping) {
        JPanel pembungkusKolom = new JPanel(new BorderLayout(8, 0));
        pembungkusKolom.setBackground(WHITE);
        pembungkusKolom.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(3, 12, 3, 8)));
        pembungkusKolom.setPreferredSize(new Dimension(430, 48));
        pembungkusKolom.setMaximumSize(new Dimension(430, 48));
        pembungkusKolom.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        pembungkusKolom.add(kolom, BorderLayout.CENTER);

        if (tombolSamping != null) {
            tombolSamping.setForeground(NAVY);
            tombolSamping.setBackground(WHITE);
            tombolSamping.setBorder(new EmptyBorder(4, 8, 4, 8));
            tombolSamping.setContentAreaFilled(false);
            tombolSamping.setFocusPainted(false);
            tombolSamping.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            pembungkusKolom.add(tombolSamping, BorderLayout.EAST);
        }
        return pembungkusKolom;
    }

    // membuat tombol utama untuk masuk, daftar, dan reset kata sandi
    public static JButton buatTombol(String teks) {
        JButton tombol = new JButton(teks);

        // biar tampilan tombol tidak mengikuti efek bawaan windows
        tombol.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        tombol.setFont(new Font("SansSerif", Font.BOLD, 15));
        tombol.setForeground(WHITE);
        tombol.setBackground(NAVY);

        // biar warna tombol tetap navy
        tombol.setOpaque(true);
        tombol.setContentAreaFilled(true);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setRolloverEnabled(false);

        // biar tombol tetap memenuhi lebar form
        tombol.setPreferredSize(new Dimension(430, 48));
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        tombol.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        return tombol;
    }

    // membuat tombol teks untuk pindah halaman
    public static JButton buatLink(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 14));
        tombol.setForeground(NAVY);
        tombol.setBorder(new EmptyBorder(6, 8, 6, 8));
        tombol.setContentAreaFilled(false);
        tombol.setFocusPainted(false);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    // membuat tombol untuk melihat atau menyembunyikan kata sandi
    public static JButton buatMata(JPasswordField kolom) {
        JButton tombolMata = new JButton("◉");
        char karakterSembunyi = kolom.getEchoChar();
        tombolMata.setToolTipText("Lihat atau sembunyikan kata sandi");
        tombolMata.addActionListener(aksi -> {
            boolean kataSandiTersembunyi = kolom.getEchoChar() != 0;
            kolom.setEchoChar(kataSandiTersembunyi ? (char) 0 : karakterSembunyi);
            tombolMata.setText(kataSandiTersembunyi ? "◎" : "◉");
        });
        return tombolMata;
    }

    // menggabungkan label dan kolom input jadi satu bagian form
    public static JPanel gabungKolom(String labelText, JComponent kolom) {
        JPanel kelompok = new JPanel();
        kelompok.setLayout(new BoxLayout(kelompok, BoxLayout.Y_AXIS));
        kelompok.setBackground(WHITE);
        kelompok.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        kelompok.add(buatLabel(labelText));
        kelompok.add(Box.createVerticalStrut(7));
        kelompok.add(kolom);
        return kelompok;
    }

    // memberi jarak antar bagian form
    public static void beriJarak(JPanel panel, int tinggi) {
        panel.add(Box.createVerticalStrut(tinggi));
    }
}
