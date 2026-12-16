package id.ac.polinema.sortik.auth.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;
import java.util.List;

public class AuthMenu implements Menu {
    private final ConsoleIO masukan;
    private final Session sesi;
    private final List<Menu> daftarMenu;

    public AuthMenu(ConsoleIO masukan, Session sesi, List<Menu> daftarMenu) {
        this.masukan = masukan;
        this.sesi = sesi;
        this.daftarMenu = daftarMenu;
    }

    @Override
    public String title() {
        return "Autentikasi SORTIK";
    }

    @Override
    public void run() {
        while (!sesi.sudahMasuk()) {
            System.out.println("\n=== AUTH SORTIK ===");
            for (int i = 0; i < daftarMenu.size(); i++) {
                System.out.println((i + 1) + ". " + daftarMenu.get(i).title());
            }
            System.out.println("0. Keluar");

            int pilihan = masukan.readInt("Pilih: ");
            if (pilihan == 0) {
                break;
            }

            try {
                if (pilihan >= 1 && pilihan <= daftarMenu.size()) {
                    daftarMenu.get(pilihan - 1).run();
                } else {
                    System.out.println("Pilihan tidak tersedia.");
                }
            } catch (RuntimeException kesalahan) {
                System.out.println("Gagal: " + kesalahan.getMessage());
            }
        }

        if (sesi.sudahMasuk()) {
            User pengguna = sesi.getUser();

            System.out.println("\nLogin berhasil!");
            System.out.println("Nama: " + pengguna.nama());
            System.out.println("Role: " + pengguna.label());
        }
    }
}
