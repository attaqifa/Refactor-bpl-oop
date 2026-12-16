
package id.ac.polinema.sortik.auth.service;

import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.repository.UserRepository;

import java.util.Locale;
import java.util.Optional;

// class ini mengatur proses login dan pendaftaran pengguna
public class AuthService {

    // batas salah login sebelum akun dikunci sementara
    private static final int BATAS_PERCOBAAN_LOGIN = 5;

    private final UserRepository repositori;
    private final PasswordHasher pengolahHashSandi;

    // repositori dan pengolah hash kata sandi diterima dari luar supaya gampang diganti saat pengujian
    public AuthService(UserRepository repositori, PasswordHasher pengolahHashSandi){
        this.repositori = repositori;
        this.pengolahHashSandi = pengolahHashSandi;
    }

    // pendaftaran dari aplikasi hanya dibuka untuk pembeli
    // pendaftaran dari aplikasi selalu membuat akun pembeli
    public User daftar(String nama, String email, String kataSandi) {
        String namaBersih = nama == null ? "" : nama.trim();
        String emailBersih = rapiEmail(email);

        cekDaftar(namaBersih, emailBersih, kataSandi);

        return repositori.simpanPembeli(namaBersih, emailBersih, pengolahHashSandi.buatHash(kataSandi));
    }

    // memeriksa email, kata sandi, status akun, dan batas login gagal
    public User masuk(String email, String kataSandi) {
        String emailBersih = rapiEmail(email);
        String kunciLogin = emailBersih;

        if (repositori.terkunci(kunciLogin)) {
            throw new IllegalArgumentException("Terlalu banyak percobaan. Coba lagi setelah 60 detik.");
        }

        Optional<String> hashTersimpan = repositori.ambilHash(emailBersih);
        boolean kataSandiCocok = hashTersimpan.isPresent() && pengolahHashSandi.cekHash(kataSandi, hashTersimpan.get());

        if (!kataSandiCocok) {
            int jumlahPercobaan = repositori.catatGagal(kunciLogin);

            if (jumlahPercobaan >= BATAS_PERCOBAAN_LOGIN) {
                throw new IllegalArgumentException("Login gagal 5 kali. Akun dikunci selama 60 detik.");
            }

            throw new IllegalArgumentException("Email atau kata sandi salah. Percobaan " + jumlahPercobaan + "/5.");
        }

        User pengguna = repositori.cariEmail(emailBersih)
            .orElseThrow(() -> new IllegalArgumentException("Akun tidak ditemukan."));

        String statusAkun = repositori.ambilStatus(emailBersih).orElse("nonaktif");

        if (!"aktif".equalsIgnoreCase(statusAkun)) {
            throw new IllegalArgumentException("Akun sedang nonaktif.");
        }
        repositori.hapusGagal(kunciLogin);

        return pengguna;
    }

    // mengecek data sebelum akun baru disimpan
    private void cekDaftar(String nama, String email, String kataSandi){
        if (nama.isBlank()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }

        if (email.isBlank()
                || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }

        if (kataSandi == null || kataSandi.length() < 8) {
            throw new IllegalArgumentException(
                    "Kata sandi minimal 8 karakter."
            );
        }
    }

    // merapikan email supaya pencarian tidak terganggu spasi atau huruf besar
    private String rapiEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
