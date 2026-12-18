package id.ac.polinema.sortik.core;

import java.util.List;

// Menu utama yang muncul setelah login
public class MainMenu {
    private final ConsoleIO io;
    private final List<Menu> menus;

    // Daftar menu dikirim dari Main
    public MainMenu(ConsoleIO io, List<Menu> menus) {
        this.io = io;
        this.menus = menus;
    }

    // Menampilkan daftar menu terus sampai pengguna memilih 0
    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== SORTIK ===");
            for (int i=0; i < menus.size(); i++) {
                System.out.println((i + 1) + ". " + menus.get(i).title());
            }
            System.out.println("0. Keluar");

            int pilihan = io.readInt("Pilih: ");
            if (pilihan == 0) {
                return;
            }
            if (pilihan < 1 || pilihan > menus.size()) {
                System.out.println("Pilihan tidak ada");
                continue;
            }

            // Menjalankan menu yang dipilih, kalau ada error program tetap berjalan
            try {
                menus.get(pilihan - 1).run();
            } catch (AppException e) {
                System.out.println("Gagal: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Terjadi kesalahan.");
            }
        }
    }
    
}
