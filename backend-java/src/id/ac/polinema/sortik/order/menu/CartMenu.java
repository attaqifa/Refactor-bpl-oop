package id.ac.polinema.sortik.order.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.catalog.entity.Product;
import id.ac.polinema.sortik.catalog.service.ProductService;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Menu;
import id.ac.polinema.sortik.order.entity.CartItem;
import id.ac.polinema.sortik.order.service.CartService;
import java.util.List;

// Tampilan keranjang di terminal
public class CartMenu implements Menu {
    private final ConsoleIO io;
    private final CartService carts;
    private final ProductService products;
    private final Session session;

    // Semua kebutuhan dikirim dari Main lewat constructor
    public CartMenu(ConsoleIO io, CartService carts, ProductService products, Session session) {
        this.io = io;
        this.carts = carts;
        this.products = products;
        this.session = session;
    }
    // Nama yang tampil di menu utama
    @Override
    public String title() {
        return "Keranjang";
    }

    // Menampilkan pilihan terus sampai pengguna memilih 0
    @Override
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== KERANJANG ===");
            System.out.println("1. Lihat keranjang");
            System.out.println("2. Tambah barang");
            System.out.println("3. Ubah jumlah");
            System.out.println("4. Hapus barang");
            System.out.println("0. Kembali");
            int choice = io.readInt("Pilih: ");
            long userId = session.getUser().getId();
            try {
                switch (choice) {
                    case 1:
                        showCart(userId);
                        break;
                    case 2:
                        carts.add(userId, readProductId(), io.readInt("Jumlah: "));
                        System.out.println("barang masuk keranjang.");
                        break;
                    case 3:
                        carts.update(userId, readProductId(), io.readInt("Jumlah baru (0 = hapus): "));
                        System.out.println("Keranjang diperbarui.");
                        break;
                    case 4:
                        carts.delete(userId, readProductId());
                        System.out.println("Barang dihapus");
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Pilihan tidak tersedia");
                }
            } catch (AppException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }
    // Menampilkan isi keranjang dan total harga
    private void showCart(long userId) {
        List<CartItem> items = carts.findByUser(userId);
        if (items.isEmpty()) {
            System.out.println("Keranjang kosong.");
            return;
        }
        long total = 0;
        for (CartItem item : items ) {
            Product product = products.findById(item.getProdukId());
            long subtotal = (long) product.hargaJual() * item.getJumlah();
            total += subtotal;
            System.out.println("#" + product.getId() + " | " + product.getNama() 
            + " | " + item.getJumlah() + " x " + product.hargaJual() + " = " + subtotal);
        } 
        System.out.println("Total: " + total);
    }
    // Membaca ID produk, error kalau bukan angka
    private long readProductId() {
        try {
            return  Long.parseLong(io.readLine("ID produk: "));
        } catch (NumberFormatException e) {
            throw new AppException("ID produk harus berupa angka");
        }
    }
}

