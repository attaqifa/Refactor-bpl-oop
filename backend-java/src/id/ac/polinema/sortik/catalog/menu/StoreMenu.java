package id.ac.polinema.sortik.catalog.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.catalog.entity.BankAccount;
import id.ac.polinema.sortik.catalog.entity.Store;
import id.ac.polinema.sortik.catalog.photo.ExternalPhoto;
import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.service.FileService;
import id.ac.polinema.sortik.catalog.service.StoreService;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;
import java.util.ArrayList;
import java.util.List;

public class StoreMenu implements Menu {
    private final ConsoleIO io;
    private final StoreService service;
    private final FileService files;
    private final Session session;

    public StoreMenu(ConsoleIO io, StoreService service, FileService files, Session session) {
        this.io = io;
        this.service = service;
        this.files = files;
        this.session = session;
    }

    @Override
    public String title() {
        return "Informasi toko";
    }

    @Override
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== INFORMASI TOKO ===");
            System.out.println("1. Lihat informasi toko dan rekening");
            if (session.getUser() != null && session.getUser().bolehKelolaToko()) {
                System.out.println("2. Ubah informasi toko");
            }
            System.out.println("0. Kembali");
            int choice = io.readInt("Pilih: ");
            try {
                switch (choice) {
                    case 1:
                        showStore(service.find());
                        break;
                    case 2:
                        requireAdmin();
                        editStore();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Pilihan tidak tersedia.");
                }
            } catch (AppException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }

    private void showStore(Store store) {
        System.out.println("Nama: " + store.getNama());
        System.out.println("Alamat: " + store.getAlamat());
        System.out.println("Jam buka: " + store.getJam());
        System.out.println("WhatsApp: " + store.getWa());
        System.out.println("Ongkir: " + store.getOngkir());
        System.out.println("Logo: " + photoUrl(store.getLogo()));
        System.out.println("QRIS: " + photoUrl(store.getQris()));
        System.out.println("Rekening:");
        if (store.getRekening().isEmpty()) {
            System.out.println("  Belum ada rekening.");
        }
        for (BankAccount account : store.getRekening()) {
            System.out.printf("  %s | %s | %s%n",
                    account.getBank(), account.getNomor(), account.getAtasNama());
        }
    }

    private void editStore() {
        Store old = service.find();
        String nama = io.readLine("Nama toko [" + old.getNama() + "]: ");
        String alamat = io.readLine("Alamat [" + old.getAlamat() + "]: ");
        String jam = io.readLine("Jam buka [" + old.getJam() + "]: ");
        String wa = io.readLine("WhatsApp [" + old.getWa() + "]: ");
        String ongkirInput = io.readLine("Ongkir [" + old.getOngkir() + "]: ");
        int ongkir = parseInteger(ongkirInput, old.getOngkir());
        PhotoSource logo = photoInput("Logo", old.getLogo());
        PhotoSource qris = photoInput("QRIS", old.getQris());
        List<BankAccount> accounts = readAccounts(old.getRekening());
        service.update(blankAs(nama, old.getNama()), blankAs(alamat, old.getAlamat()),
                blankAs(jam, old.getJam()), blankAs(wa, old.getWa()), ongkir,
                logo, qris, accounts);
        System.out.println("Informasi toko berhasil diperbarui.");
    }

    private List<BankAccount> readAccounts(List<BankAccount> oldAccounts) {
        String countInput = io.readLine("Jumlah rekening (0–10) [" + oldAccounts.size() + "]: ");
        int count = parseInteger(countInput, oldAccounts.size());
        if (count < 0 || count > 10) {
            throw new AppException("Rekening maksimal 10.");
        }
        List<BankAccount> accounts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BankAccount old = i < oldAccounts.size() ? oldAccounts.get(i) : null;
            String bank = io.readLine("Bank #" + (i + 1) + (old == null ? ": " : " [" + old.getBank() + "]: "));
            String nomor = io.readLine("Nomor rekening #" + (i + 1)
                    + (old == null ? ": " : " [" + old.getNomor() + "]: "));
            String atasNama = io.readLine("Atas nama #" + (i + 1)
                    + (old == null ? ": " : " [" + old.getAtasNama() + "]: "));
            accounts.add(new BankAccount(
                    old == null ? bank : blankAs(bank, old.getBank()),
                    old == null ? nomor : blankAs(nomor, old.getNomor()),
                    old == null ? atasNama : blankAs(atasNama, old.getAtasNama())));
        }
        return accounts;
    }

    private PhotoSource photoInput(String label, PhotoSource old) {
        String oldValue = old == null ? "kosong" : old.url();
        String value = io.readLine(label + " [" + oldValue
                + "] (kosongkan tetap, '-' hapus, 1 tautan, 2 unggah): ");
        if (value.isEmpty()) {
            return old;
        }
        if (value.equals("-")) {
            return null;
        }
        try {
            int choice = Integer.parseInt(value);
            if (choice == 1) {
                return new ExternalPhoto(io.readLine("Tautan HTTPS: "));
            }
            if (choice == 2) {
                return files.uploadPhoto(io.readLine("Path berkas JPG/PNG/WebP: "));
            }
        } catch (NumberFormatException e) {
            throw new AppException("Masukkan 1 untuk tautan atau 2 untuk unggahan.");
        } catch (IllegalArgumentException e) {
            throw new AppException(e.getMessage());
        }
        throw new AppException("Pilihan sumber foto tidak tersedia.");
    }

    private String photoUrl(PhotoSource photo) {
        return photo == null ? "-" : photo.url();
    }

    private int parseInteger(String value, int fallback) {
        if (value.isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new AppException("Masukkan bilangan bulat yang valid.");
        }
    }

    private String blankAs(String value, String fallback) {
        return value.isEmpty() ? fallback : value;
    }

    private void requireAdmin() {
        if (session.getUser() == null || !session.getUser().bolehKelolaToko()) {
            throw new AppException("Hanya admin yang dapat mengubah informasi toko.");
        }
    }
}
