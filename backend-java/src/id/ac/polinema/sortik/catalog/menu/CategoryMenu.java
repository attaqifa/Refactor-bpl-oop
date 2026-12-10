package id.ac.polinema.sortik.catalog.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.catalog.entity.Category;
import id.ac.polinema.sortik.catalog.service.CategoryService;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;

public class CategoryMenu implements Menu {
    private final ConsoleIO io;
    private final CategoryService service;
    private final Session session;

    public CategoryMenu(ConsoleIO io, CategoryService service, Session session) {
        this.io = io;
        this.service = service;
        this.session = session;
    }

    @Override
    public String title() {
        return "Kategori produk";
    }

    @Override
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== KATEGORI ===");
            System.out.println("1. Lihat kategori");
            if (canManageCatalog()) {
                System.out.println("2. Tambah kategori");
                System.out.println("3. Edit kategori");
                System.out.println("4. Hapus kategori");
            }
            System.out.println("0. Kembali");
            int choice = io.readInt("Pilih: ");
            try {
                switch (choice) {
                    case 1:
                        list();
                        break;
                    case 2:
                        requireCatalogAccess();
                        service.create(io.readLine("Nama kategori: "), io.readLine("Nama ikon Lucide: "));
                        System.out.println("Kategori berhasil ditambahkan.");
                        break;
                    case 3:
                        requireCatalogAccess();
                        edit();
                        break;
                    case 4:
                        requireCatalogAccess();
                        delete();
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

    private void list() {
        for (Category category : service.findAll()) {
            System.out.printf("%s | %s | ikon: %s%n",
                    category.getId(), category.getNama(), category.getLucide());
        }
    }

    private void edit() {
        String id = io.readLine("ID kategori: ");
        Category current = service.findAll().stream()
                .filter(category -> category.getId().equals(id))
                .findFirst().orElseThrow(() -> new AppException("Kategori tidak ditemukan."));
        String nama = io.readLine("Nama [" + current.getNama() + "]: ");
        String icon = io.readLine("Ikon [" + current.getLucide() + "]: ");
        service.update(id, nama.isEmpty() ? current.getNama() : nama,
                icon.isEmpty() ? current.getLucide() : icon);
        System.out.println("Kategori berhasil diperbarui.");
    }

    private void delete() {
        String id = io.readLine("ID kategori: ");
        if (io.confirm("Hapus kategori " + id + "?")) {
            service.delete(id);
            System.out.println("Kategori berhasil dihapus.");
        }
    }

    private boolean canManageCatalog() {
        return session.getUser() != null && session.getUser().bolehLihatSemuaPesanan();
    }

    private void requireCatalogAccess() {
        if (!canManageCatalog()) {
            throw new AppException("Hanya staff/admin yang dapat mengelola kategori.");
        }
    }
}
